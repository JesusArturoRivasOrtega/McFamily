package com.example.mcfamily.presentation.screens.chatbot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcfamily.domain.model.ChatMessage
import com.example.mcfamily.domain.repository.AuthRepository
import com.example.mcfamily.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isTyping: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        loadInitialChat()
    }

    private fun loadInitialChat() {
        val userId = authRepository.currentUserId ?: return

        viewModelScope.launch {
            chatRepository.getInitialGreeting()
        }

        viewModelScope.launch {
            chatRepository.getMessages(userId).collect { msgs ->
                _uiState.update {
                    it.copy(
                        messages = msgs,
                        errorMessage = null
                    )
                }
            }
        }
    }

    fun updateInput(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun restartConversation() {
        viewModelScope.launch {
            chatRepository.resetConversation()
            _uiState.update {
                it.copy(
                    inputText = "",
                    isTyping = false,
                    errorMessage = null
                )
            }
        }
    }

    fun sendMessage(text: String? = null) {
        val msg = (text ?: _uiState.value.inputText).trim()
        if (msg.isBlank()) return

        val userId = authRepository.currentUserId
        if (userId == null) {
            _uiState.update { it.copy(errorMessage = "No se encontró la sesión del usuario.") }
            return
        }

        if (_uiState.value.isTyping) return

        _uiState.update {
            it.copy(
                inputText = "",
                isTyping = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val result = chatRepository.sendMessage(userId, msg)
            _uiState.update {
                it.copy(
                    isTyping = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }
}