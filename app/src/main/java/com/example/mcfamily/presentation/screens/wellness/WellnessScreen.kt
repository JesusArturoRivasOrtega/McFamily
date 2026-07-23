package com.example.mcfamily.presentation.screens.wellness

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.YuvImage
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mcfamily.domain.model.EmotionLevel
import com.example.mcfamily.presentation.theme.*
import kotlinx.coroutines.guava.await
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

private const val TAG = "WellnessCamera"

// ─────────────────────────────────────────────────────────────────────────────
// WellnessScreen
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WellnessScreen(
    onBack: () -> Unit,
    viewModel: WellnessViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            kotlinx.coroutines.delay(1500)
            viewModel.resetState()
            onBack()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
        TopAppBar(
            title = {
                Column {
                    Text("Check-in emocional", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("¿Cómo te sientes hoy?",
                        style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
        )

        StepProgressBar(
            currentStep = state.currentStep,
            totalSteps  = WellnessViewModel.TOTAL_STEPS
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            when (state.currentStep) {
                1 -> StepOneEmotion(state.selectedEmotion, viewModel::selectEmotion)
                2 -> StepTwoSliders(
                    state.sleepScore, state.energyScore, state.stressScore,
                    viewModel::updateSleep, viewModel::updateEnergy, viewModel::updateStress
                )
                3 -> StepSelfie(
                    selfieState = state.selfieState,
                    onCapture   = viewModel::classifySelfie,
                    onRetry     = viewModel::retrySelfie
                )
                4 -> StepNotes(state.notes, viewModel::updateNotes)
            }
            Spacer(Modifier.height(8.dp))
        }

        NavigationButtons(
            currentStep = state.currentStep,
            totalSteps  = WellnessViewModel.TOTAL_STEPS,
            canContinue = state.canContinue,
            isSaving    = state.isSaving,
            onBack      = viewModel::previousStep,
            onNext      = viewModel::nextStep,
            onSave      = viewModel::saveCheckIn
        )

        MotivationalBanner()
        Spacer(Modifier.height(80.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Paso 3 – Selfie
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepSelfie(
    selfieState: SelfieState,
    onCapture: (Bitmap) -> Unit,
    onRetry: () -> Unit
) {
    val context = LocalContext.current

    // ── Estado del permiso ────────────────────────────────────────────────────
    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }
    // true  = el usuario tocó "Denegar" la primera vez
    // false = nunca se preguntó, o ya concedido
    var askedOnce by remember { mutableStateOf(false) }

    // Lanzador del diálogo del sistema
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        askedOnce = true
        Log.d(TAG, "Permiso de cámara: $granted")
    }

    // Pedir permiso automáticamente al entrar al paso (solo si no está concedido)
    LaunchedEffect(Unit) {
        if (!permissionGranted) {
            Log.d(TAG, "Lanzando diálogo de permiso de cámara...")
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(
            modifier            = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "¿Cómo te ves hoy?",
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign  = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Tómate una selfie y detectamos tu expresión",
                style     = MaterialTheme.typography.bodyMedium,
                color     = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))

            when {
                // ── Permiso denegado permanentemente → ir a Ajustes ──────────
                !permissionGranted && askedOnce -> {
                    PermanentlyDeniedBanner(
                        onOpenSettings = {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                            )
                        }
                    )
                }

                // ── Permiso aún no concedido (esperando diálogo) ─────────────
                !permissionGranted -> {
                    WaitingPermissionIndicator(
                        onRequestAgain = {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    )
                }

                // ── Analizando imagen con TFLite ─────────────────────────────
                selfieState is SelfieState.Classifying -> ClassifyingIndicator()

                // ── Resultado listo ──────────────────────────────────────────
                selfieState is SelfieState.Result -> SelfieResultCard(selfieState, onRetry)

                // ── Cámara lista (Idle o NothingDetected) ────────────────────
                else -> {
                    if (selfieState is SelfieState.NothingDetected) {
                        RetryBanner(selfieState.retryCount)
                        Spacer(Modifier.height(12.dp))
                    }
                    // key(permissionGranted) garantiza que CameraPreviewWithCapture
                    // se recrea (y relanza su LaunchedEffect) cuando el permiso cambia
                    key(permissionGranted) {
                        CameraPreviewWithCapture(onCapture = onCapture)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Sub-composables de permisos
// ─────────────────────────────────────────────────────────────────────────────

/** Indicador mientras el diálogo del sistema está en pantalla */
@Composable
private fun WaitingPermissionIndicator(onRequestAgain: () -> Unit) {
    Column(
        modifier            = Modifier.fillMaxWidth().padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = WellnessBlue, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(12.dp))
        Text(
            "Esperando permiso de cámara…",
            color     = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onRequestAgain,
            shape   = RoundedCornerShape(12.dp)
        ) {
            Icon(
                Icons.Default.CameraAlt,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text("Pedir permiso")
        }
    }
}

/** Cuando el usuario denegó permanentemente */
@Composable
private fun PermanentlyDeniedBanner(onOpenSettings: () -> Unit) {
    Column(
        modifier            = Modifier.fillMaxWidth().padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.CameraAlt,
            contentDescription = null,
            modifier = Modifier.size(52.dp),
            tint     = TextTertiary
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Permiso de cámara denegado",
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Para usar esta función ve a Ajustes → Permisos → Cámara y actívala.",
            style     = MaterialTheme.typography.bodySmall,
            color     = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onOpenSettings,
            shape   = RoundedCornerShape(12.dp),
            colors  = ButtonDefaults.buttonColors(containerColor = WellnessBlue)
        ) {
            Icon(
                Icons.Default.Settings,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Abrir Ajustes")
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Vista de cámara
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CameraPreviewWithCapture(onCapture: (Bitmap) -> Unit) {
    val context        = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor       = remember { Executors.newSingleThreadExecutor() }
    val captureRef     = remember { mutableStateOf<ImageCapture?>(null) }
    var cameraError    by remember { mutableStateOf<String?>(null) }

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType          = PreviewView.ScaleType.FILL_CENTER
        }
    }

    LaunchedEffect(Unit) {
        Log.d(TAG, "Iniciando cámara…")
        runCatching {
            val provider = ProcessCameraProvider.getInstance(context).await()

            val preview = Preview.Builder().build()
                .also { it.setSurfaceProvider(previewView.surfaceProvider) }

            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            captureRef.value = capture

            val selector = runCatching {
                CameraSelector.Builder()
                    .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
                    .build()
            }.getOrDefault(CameraSelector.DEFAULT_FRONT_CAMERA)

            provider.unbindAll()
            provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
            Log.d(TAG, "Cámara lista ✓")

        }.onFailure { e ->
            Log.e(TAG, "Error: ${e.message}", e)
            cameraError = e.localizedMessage ?: "Error desconocido"
        }
    }

    DisposableEffect(Unit) { onDispose { executor.shutdown() } }

    // ── Error ─────────────────────────────────────────────────────────────────
    if (cameraError != null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape    = RoundedCornerShape(12.dp),
            colors   = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
        ) {
            Column(
                modifier            = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Warning, contentDescription = null,
                    tint     = Color(0xFFE53935),
                    modifier = Modifier.size(40.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text("No se pudo iniciar la cámara", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    cameraError!!,
                    style     = MaterialTheme.typography.bodySmall,
                    color     = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    // ── Preview + botón disparador ────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .clip(RoundedCornerShape(12.dp))
    ) {
        AndroidView(
            factory  = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier        = Modifier.fillMaxSize().padding(bottom = 20.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .background(Color.White.copy(alpha = 0.92f), CircleShape)
                    .border(3.dp, WellnessBlue, CircleShape)
                    .clickable {
                        val ic = captureRef.value ?: run {
                            Log.w(TAG, "ImageCapture es null"); return@clickable
                        }
                        Log.d(TAG, "Capturando foto…")
                        ic.takePicture(executor,
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(proxy: ImageProxy) {
                                    Log.d(TAG, "Captura OK ${proxy.width}×${proxy.height}")
                                    val bmp = proxyToBitmap(proxy)
                                    proxy.close()
                                    bmp?.let { onCapture(it) }
                                        ?: Log.w(TAG, "proxyToBitmap devolvió null")
                                }
                                override fun onError(e: ImageCaptureException) {
                                    Log.e(TAG, "Error captura", e)
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = "Tomar selfie",
                    tint     = WellnessBlue,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }

    Spacer(Modifier.height(10.dp))
    Text(
        "Toca 📷 para capturar tu expresión",
        style     = MaterialTheme.typography.bodySmall,
        color     = TextSecondary,
        textAlign = TextAlign.Center,
        modifier  = Modifier.fillMaxWidth()
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Indicadores de estado
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ClassifyingIndicator() {
    Box(
        modifier        = Modifier.fillMaxWidth().height(300.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = WellnessBlue)
            Spacer(Modifier.height(12.dp))
            Text("Analizando tu expresión…", color = TextSecondary)
        }
    }
}

@Composable
private fun RetryBanner(retryCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("📷", fontSize = 20.sp)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    "No detectamos tu rostro",
                    style      = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Busca buena luz y mira directo a la cámara. Intento #${retryCount + 1}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Resultado de la selfie
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SelfieResultCard(result: SelfieState.Result, onRetry: () -> Unit) {
    val (emoji, accentColor) = when (result.label) {
        "FELIZ"   -> "😊" to Color(0xFF43A047)
        "TRISTE"  -> "😢" to Color(0xFF1565C0)
        "ENOJADO" -> "😠" to Color(0xFFE53935)
        "SERIO"   -> "😐" to Color(0xFF757575)
        else      -> "🤔" to Color(0xFF9C27B0)
    }
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(accentColor.copy(alpha = 0.12f), CircleShape)
                .border(3.dp, accentColor, CircleShape),
            contentAlignment = Alignment.Center
        ) { Text(emoji, fontSize = 48.sp) }

        Spacer(Modifier.height(12.dp))
        Text(
            result.label,
            style      = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color      = accentColor
        )
        Text(
            "${(result.confidence * 100).toInt()}% de confianza",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape    = RoundedCornerShape(12.dp),
            colors   = CardDefaults.cardColors(containerColor = accentColor.copy(alpha = 0.08f))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                Text("💛", fontSize = 20.sp)
                Spacer(Modifier.width(10.dp))
                Text(
                    result.encouragement,
                    style      = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        TextButton(onClick = onRetry) {
            Icon(
                Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint     = TextSecondary
            )
            Spacer(Modifier.width(4.dp))
            Text("Volver a tomar selfie", color = TextSecondary)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Conversión ImageProxy → Bitmap
// ─────────────────────────────────────────────────────────────────────────────

private fun proxyToBitmap(proxy: ImageProxy): Bitmap? = runCatching {
    when (proxy.format) {
        ImageFormat.JPEG -> {
            val buf   = proxy.planes[0].buffer.also { it.rewind() }
            val bytes = ByteArray(buf.remaining()).also { buf.get(it) }
            val bmp   = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: return null
            rotateBitmap(bmp, proxy.imageInfo.rotationDegrees.toFloat())
        }
        ImageFormat.YUV_420_888 -> {
            val yBuf = proxy.planes[0].buffer; val ySize = yBuf.remaining()
            val uBuf = proxy.planes[1].buffer; val uSize = uBuf.remaining()
            val vBuf = proxy.planes[2].buffer; val vSize = vBuf.remaining()
            val nv21 = ByteArray(ySize + uSize + vSize)
            yBuf.get(nv21, 0, ySize); vBuf.get(nv21, ySize, vSize)
            uBuf.get(nv21, ySize + vSize, uSize)
            val yuv  = android.graphics.YuvImage(nv21, ImageFormat.NV21, proxy.width, proxy.height, null)
            val out  = ByteArrayOutputStream()
            yuv.compressToJpeg(Rect(0, 0, proxy.width, proxy.height), 90, out)
            val bytes = out.toByteArray()
            val bmp   = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: return null
            rotateBitmap(bmp, proxy.imageInfo.rotationDegrees.toFloat())
        }
        else -> { Log.w(TAG, "Formato no soportado: ${proxy.format}"); null }
    }
}.getOrNull()

private fun rotateBitmap(bmp: Bitmap, degrees: Float): Bitmap {
    if (degrees == 0f) return bmp
    return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height,
        Matrix().apply { postRotate(degrees) }, true)
}

// ─────────────────────────────────────────────────────────────────────────────
// Pasos 1, 2 y 4
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepProgressBar(currentStep: Int, totalSteps: Int) {
    Row(
        modifier             = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(totalSteps) { index ->
            Box(
                modifier = Modifier.weight(1f).height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (index < currentStep) WellnessBlue else DividerColor)
            )
        }
    }
}

@Composable
private fun StepOneEmotion(selected: EmotionLevel?, onSelect: (EmotionLevel) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("¿Cómo te sientes\nemocionalmente?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                EmotionOption(EmotionLevel.VERY_BAD,  EmotionVeryBad,  selected == EmotionLevel.VERY_BAD,  onSelect)
                EmotionOption(EmotionLevel.BAD,       EmotionBad,      selected == EmotionLevel.BAD,       onSelect)
                EmotionOption(EmotionLevel.NEUTRAL,   EmotionNeutral,  selected == EmotionLevel.NEUTRAL,   onSelect)
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                EmotionOption(EmotionLevel.GOOD,      EmotionGood,     selected == EmotionLevel.GOOD,      onSelect)
                EmotionOption(EmotionLevel.VERY_GOOD, EmotionVeryGood, selected == EmotionLevel.VERY_GOOD, onSelect)
            }
        }
    }
}

@Composable
private fun EmotionOption(
    emotion: EmotionLevel, bgColor: Color, isSelected: Boolean, onSelect: (EmotionLevel) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onSelect(emotion) }) {
        Box(
            modifier = Modifier.size(64.dp)
                .then(if (isSelected) Modifier.border(3.dp, WellnessBlue, CircleShape) else Modifier)
                .background(bgColor.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) { Text(emotion.emoji, fontSize = 28.sp) }
        Spacer(Modifier.height(4.dp))
        Text(emotion.label, style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) WellnessBlue else TextSecondary)
    }
}

@Composable
private fun StepTwoSliders(
    sleepScore: Int, energyScore: Int, stressScore: Int,
    onSleepChange: (Int) -> Unit, onEnergyChange: (Int) -> Unit, onStressChange: (Int) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Cuéntanos un poco más",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(28.dp))
            WellnessSlider("¿Cómo dormiste?",  sleepScore,  onSleepChange,  "Muy mal",     "Excelente")
            Spacer(Modifier.height(20.dp))
            WellnessSlider("Nivel de energía", energyScore, onEnergyChange, "Sin energía", "Mucha energía")
            Spacer(Modifier.height(20.dp))
            WellnessSlider("Nivel de estrés",  stressScore, onStressChange, "Nada",        "Mucho estrés")
        }
    }
}

@Composable
private fun WellnessSlider(
    label: String, value: Int, onValueChange: (Int) -> Unit,
    startLabel: String, endLabel: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text("$value/10", style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold, color = WellnessBlue)
        }
        Slider(value = value.toFloat(), onValueChange = { onValueChange(it.toInt()) },
            valueRange = 1f..10f, steps = 8, modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(thumbColor = SliderTrackActive,
                activeTrackColor = SliderTrackActive, inactiveTrackColor = SliderTrackInactive))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(startLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(endLabel,   style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}

@Composable
private fun StepNotes(notes: String, onNotesChange: (String) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("¿Quieres agregar algo más?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("Opcional: Comparte lo que sientes o lo que te preocupa",
                style = MaterialTheme.typography.bodyMedium, color = TextSecondary,
                textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(value = notes, onValueChange = onNotesChange,
                modifier    = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                placeholder = { Text("Escribe aquí tus pensamientos...") },
                shape       = RoundedCornerShape(12.dp))
        }
    }
}

@Composable
private fun NavigationButtons(
    currentStep: Int, totalSteps: Int, canContinue: Boolean,
    isSaving: Boolean, onBack: () -> Unit, onNext: () -> Unit, onSave: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (currentStep > 1) {
            OutlinedButton(onClick = onBack,
                modifier = Modifier.weight(1f).height(48.dp),
                shape    = RoundedCornerShape(12.dp)
            ) { Text("Atrás") }
        }
        if (currentStep < totalSteps) {
            Button(onClick = onNext, enabled = canContinue,
                modifier = Modifier.weight(1f).height(48.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = WellnessBlue)
            ) { Text("Continuar") }
        } else {
            Button(onClick = onSave, enabled = canContinue && !isSaving,
                modifier = Modifier.weight(1f).height(48.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
            ) {
                if (isSaving) CircularProgressIndicator(Modifier.size(20.dp),
                    color = Color.White, strokeWidth = 2.dp)
                else Text("Guardar check-in")
            }
        }
    }
}

@Composable
private fun MotivationalBanner() {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BannerPinkBackground)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("💛", fontSize = 20.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Cada día es diferente, y está bien.",
                    style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("Compartir cómo te sientes nos ayuda a apoyarte mejor.",
                    style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}