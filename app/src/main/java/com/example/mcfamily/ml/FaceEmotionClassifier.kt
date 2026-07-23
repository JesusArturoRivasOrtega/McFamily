package com.example.mcfamily.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

/**
 * Wraps the model_unquant.tflite face emotion classifier.
 *
 * Model spec (confirmed via Python introspection):
 *   Input  → [1, 224, 224, 3]  float32   (pixels normalised to [0,1])
 *   Output → [1, 5]            float32
 *   Labels → 0 ENOJADO | 1 FELIZ | 2 SERIO | 3 TRISTE | 4 NO SE DETECTA NADA
 */
class FaceEmotionClassifier(context: Context) {

    private val interpreter: Interpreter
    private val labels = listOf("ENOJADO", "FELIZ", "SERIO", "TRISTE", "NO SE DETECTA NADA")

    companion object {
        private const val MODEL_FILE = "model_unquant.tflite"
        private const val INPUT_SIZE = 224
        private const val PIXEL_SIZE = 3          // R G B
        private const val BYTES_PER_FLOAT = 4
    }

    init {
        val options = Interpreter.Options().apply { setNumThreads(4) }
        interpreter = Interpreter(loadModelFile(context), options)
    }

    /** Returns the predicted label and confidence in [0,1]. */
    fun classify(source: Bitmap): Pair<String, Float> {
        val scaled = scaleBitmap(source)
        val inputBuffer = bitmapToByteBuffer(scaled)

        // Output buffer: 1 × 5 floats
        val output = Array(1) { FloatArray(labels.size) }
        interpreter.run(inputBuffer, output)

        val scores = output[0]
        val maxIdx = scores.indices.maxByOrNull { scores[it] } ?: 4
        return Pair(labels[maxIdx], scores[maxIdx])
    }

    fun close() = interpreter.close()

    // ── Private helpers ──────────────────────────────────────────────────────

    private fun loadModelFile(context: Context): MappedByteBuffer {
        val assetFd = context.assets.openFd(MODEL_FILE)
        val inputStream = FileInputStream(assetFd.fileDescriptor)
        return inputStream.channel.map(
            FileChannel.MapMode.READ_ONLY,
            assetFd.startOffset,
            assetFd.declaredLength
        )
    }

    private fun scaleBitmap(src: Bitmap): Bitmap {
        if (src.width == INPUT_SIZE && src.height == INPUT_SIZE) return src
        val scaleX = INPUT_SIZE.toFloat() / src.width
        val scaleY = INPUT_SIZE.toFloat() / src.height
        val matrix = Matrix().apply { setScale(scaleX, scaleY) }
        return Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
    }

    private fun bitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val buffer = ByteBuffer
            .allocateDirect(1 * INPUT_SIZE * INPUT_SIZE * PIXEL_SIZE * BYTES_PER_FLOAT)
            .apply { order(ByteOrder.nativeOrder()) }

        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)

        for (pixel in pixels) {
            buffer.putFloat(((pixel shr 16) and 0xFF) / 255.0f) // R
            buffer.putFloat(((pixel shr 8)  and 0xFF) / 255.0f) // G
            buffer.putFloat((pixel           and 0xFF) / 255.0f) // B
        }
        return buffer
    }
}