package com.example.mcfamily.presentation.screens.wellness

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcfamily.domain.model.EmotionLevel
import com.example.mcfamily.domain.model.WellnessCheckIn
import com.example.mcfamily.domain.repository.AuthRepository
import com.example.mcfamily.domain.repository.WellnessRepository
import com.example.mcfamily.ml.FaceEmotionClassifier
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date
import javax.inject.Inject

// ── Estados posibles del selfie ───────────────────────────────────────────────

sealed class SelfieState {
    object Idle : SelfieState()                                      // cámara lista
    object Classifying : SelfieState()                               // ejecutando TFLite
    data class NothingDetected(val retryCount: Int) : SelfieState()  // clase 4
    data class Result(
        val label: String,
        val confidence: Float,
        val encouragement: String
    ) : SelfieState()
}

// ── UI State ──────────────────────────────────────────────────────────────────

data class WellnessUiState(
    val currentStep: Int = 1,
    // Paso 1 – selector de emoción
    val selectedEmotion: EmotionLevel? = null,
    // Paso 2 – sliders
    val sleepScore: Int = 5,
    val energyScore: Int = 5,
    val stressScore: Int = 5,
    // Paso 3 – selfie
    val selfieState: SelfieState = SelfieState.Idle,
    // Paso 4 – notas
    val notes: String = "",
    // Persistencia
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
) {
    /**
     * Flujo de pasos:
     *   1 → Emoción    (requiere selección para continuar)
     *   2 → Sliders    (siempre puede continuar)
     *   3 → Selfie     (requiere resultado válido para continuar)
     *   4 → Notas      (siempre puede guardar)
     */
    val canContinue: Boolean get() = when (currentStep) {
        1    -> selectedEmotion != null
        3    -> selfieState is SelfieState.Result   // selfie válida requerida
        else -> true
    }
}

// ── ViewModel ─────────────────────────────────────────────────────────────────

@HiltViewModel
class WellnessViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val authRepository: AuthRepository,
    private val wellnessRepository: WellnessRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WellnessUiState())
    val uiState: StateFlow<WellnessUiState> = _uiState.asStateFlow()

    // ── Navegación entre pasos ────────────────────────────────────────────────

    fun nextStep() {
        val current = _uiState.value.currentStep
        if (current < TOTAL_STEPS) _uiState.update { it.copy(currentStep = current + 1) }
    }

    fun previousStep() {
        val current = _uiState.value.currentStep
        if (current > 1) {
            // Al retroceder desde notas (paso 4) hacia selfie (paso 3) se reinicia la cámara
            val newSelfie = if (current == 4) SelfieState.Idle else _uiState.value.selfieState
            _uiState.update { it.copy(currentStep = current - 1, selfieState = newSelfie) }
        }
    }

    // ── Paso 1 ────────────────────────────────────────────────────────────────

    fun selectEmotion(emotion: EmotionLevel) {
        _uiState.update { it.copy(selectedEmotion = emotion) }
    }

    // ── Paso 2 ────────────────────────────────────────────────────────────────

    fun updateSleep(value: Int)  { _uiState.update { it.copy(sleepScore  = value) } }
    fun updateEnergy(value: Int) { _uiState.update { it.copy(energyScore = value) } }
    fun updateStress(value: Int) { _uiState.update { it.copy(stressScore = value) } }

    // ── Paso 3 – clasificador de expresión facial ─────────────────────────────

    fun classifySelfie(bitmap: Bitmap) {
        _uiState.update { it.copy(selfieState = SelfieState.Classifying) }

        viewModelScope.launch {
            val (label, confidence) = withContext(Dispatchers.Default) {
                val classifier = FaceEmotionClassifier(appContext)
                val result = classifier.classify(bitmap)
                classifier.close()
                result
            }

            val newSelfieState = if (label == "NO SE DETECTA NADA") {
                val retries = (_uiState.value.selfieState as? SelfieState.NothingDetected)
                    ?.retryCount ?: 0
                SelfieState.NothingDetected(retryCount = retries + 1)
            } else {
                SelfieState.Result(
                    label = label,
                    confidence = confidence,
                    encouragement = encouragementFor(label)
                )
            }

            _uiState.update { it.copy(selfieState = newSelfieState) }
        }
    }

    fun retrySelfie() {
        _uiState.update { it.copy(selfieState = SelfieState.Idle) }
    }

    // ── Paso 4 – notas ────────────────────────────────────────────────────────

    fun updateNotes(value: String) { _uiState.update { it.copy(notes = value) } }

    // ── Guardar check-in ──────────────────────────────────────────────────────

    fun saveCheckIn() {
        val userId = authRepository.currentUserId ?: return
        val s = _uiState.value
        // Guardia: la selfie siempre debería existir llegado este punto
        if (s.selfieState !is SelfieState.Result) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            val checkIn = WellnessCheckIn(
                familyId     = userId,
                date         = Date(),
                emotionLevel = s.selectedEmotion ?: EmotionLevel.NEUTRAL,
                sleepScore   = s.sleepScore,
                energyScore  = s.energyScore,
                stressScore  = s.stressScore,
                notes        = buildNotes(s)   // fusiona notas de texto + resultado de selfie
            )

            wellnessRepository.saveCheckIn(checkIn)
                .onSuccess  { _uiState.update { it.copy(isSaving = false, isSaved = true) } }
                .onFailure  { e -> _uiState.update { it.copy(isSaving = false, error = e.message) } }
        }
    }

    fun resetState() {
        _uiState.value = WellnessUiState()
    }

    // ── Helpers privados ──────────────────────────────────────────────────────

    private fun encouragementFor(label: String): String = when (label) {
        "FELIZ"   -> "¡Tu sonrisa lo dice todo! Cada momento de alegría es un regalo que mereces. 😊"
        "TRISTE"  -> "Es completamente válido sentirse triste. No estás sola — aquí estamos para ti. 🤗"
        "ENOJADO" -> "El enojo también es una emoción válida. Respira profundo… estás haciendo lo mejor que puedes. 💪"
        "SERIO"   -> "Tu fortaleza y determinación son admirables. Cuídate mucho. ❤️"
        else      -> "Gracias por tomarte un momento para ti. Eso ya es un acto de valentía. 💛"
    }

    private fun buildNotes(s: WellnessUiState): String {
        val selfieNote = (s.selfieState as? SelfieState.Result)?.let {
            "[Selfie: ${it.label} – ${(it.confidence * 100).toInt()}%]"
        } ?: ""
        return when {
            s.notes.isBlank()   -> selfieNote
            selfieNote.isBlank() -> s.notes
            else                 -> "${s.notes}\n$selfieNote"
        }
    }

    companion object {
        const val TOTAL_STEPS = 4
    }
}