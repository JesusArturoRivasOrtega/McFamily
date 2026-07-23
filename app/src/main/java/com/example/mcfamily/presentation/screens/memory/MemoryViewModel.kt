package com.example.mcfamily.presentation.screens.memory

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcfamily.domain.model.MemoryEntry
import com.example.mcfamily.domain.repository.AuthRepository
import com.example.mcfamily.domain.repository.MemoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.util.Date
import javax.inject.Inject

data class MemoryUiState(
    val memories: List<MemoryEntry> = emptyList(),
    val memoryCount: Int = 0,
    val isLoading: Boolean = true,
    val showAddDialog: Boolean = false,
    val newTitle: String = "",
    val newContent: String = "",
    val newPhotoBase64: String? = null,
    val isSaving: Boolean = false
)

@HiltViewModel
class MemoryViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val memoryRepository: MemoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemoryUiState())
    val uiState: StateFlow<MemoryUiState> = _uiState.asStateFlow()

    init {
        loadMemories()
    }

    private fun loadMemories() {
        val userId = authRepository.currentUserId ?: return

        viewModelScope.launch {
            memoryRepository.getMemories(userId).collect { list ->
                _uiState.update {
                    it.copy(
                        memories = list,
                        memoryCount = list.size,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun showAddDialog() {
        _uiState.update { it.copy(showAddDialog = true) }
    }

    fun hideAddDialog() {
        _uiState.update {
            it.copy(
                showAddDialog = false,
                newTitle = "",
                newContent = "",
                newPhotoBase64 = null,
                isSaving = false
            )
        }
    }

    fun updateTitle(v: String) {
        _uiState.update { it.copy(newTitle = v) }
    }

    fun updateContent(v: String) {
        _uiState.update { it.copy(newContent = v) }
    }

    fun setPhotoFromUri(uri: Uri?) {
        if (uri == null) return

        runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val bitmap = BitmapFactory.decodeStream(input)
                if (bitmap != null) {
                    _uiState.update { it.copy(newPhotoBase64 = bitmap.toCompressedBase64()) }
                }
            }
        }
    }

    fun setPhotoFromBitmap(bitmap: Bitmap?) {
        if (bitmap == null) return
        _uiState.update { it.copy(newPhotoBase64 = bitmap.toCompressedBase64()) }
    }

    fun removePhoto() {
        _uiState.update { it.copy(newPhotoBase64 = null) }
    }

    fun saveMemory() {
        val userId = authRepository.currentUserId ?: return
        val s = _uiState.value
        if (s.newTitle.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            val memory = MemoryEntry(
                familyId = userId,
                title = s.newTitle,
                content = s.newContent,
                date = Date(),
                photoBase64 = s.newPhotoBase64,
                tags = extractTags(s.newContent)
            )

            memoryRepository.addMemory(memory)

            _uiState.update {
                it.copy(
                    isSaving = false,
                    showAddDialog = false,
                    newTitle = "",
                    newContent = "",
                    newPhotoBase64 = null
                )
            }
        }
    }

    fun deleteMemory(id: String) {
        viewModelScope.launch {
            memoryRepository.deleteMemory(id)
        }
    }

    private fun extractTags(content: String): List<String> {
        val tags = mutableListOf<String>()
        val lower = content.lowercase()

        if (lower.contains("lleg") || lower.contains("primer")) tags.add("llegada")
        if (lower.contains("feliz") || lower.contains("bien") || lower.contains("alegr")) tags.add("positivo")
        if (lower.contains("difícil") || lower.contains("triste")) tags.add("reflexión")
        if (lower.contains("doctor") || lower.contains("médic") || lower.contains("consult")) tags.add("médico")
        if (tags.isEmpty()) tags.add("recuerdo")

        return tags
    }

    private fun Bitmap.toCompressedBase64(): String {
        val resized = resizeBitmap(this, 1280)
        val output = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, 75, output)
        val bytes = output.toByteArray()
        return Base64.encodeToString(bytes, Base64.DEFAULT)
    }

    private fun resizeBitmap(bitmap: Bitmap, maxSize: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        if (width <= maxSize && height <= maxSize) return bitmap

        val ratio = width.toFloat() / height.toFloat()
        val newWidth: Int
        val newHeight: Int

        if (ratio > 1f) {
            newWidth = maxSize
            newHeight = (maxSize / ratio).toInt()
        } else {
            newHeight = maxSize
            newWidth = (maxSize * ratio).toInt()
        }

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}