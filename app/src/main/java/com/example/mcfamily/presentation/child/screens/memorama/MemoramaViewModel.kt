package com.example.mcfamily.presentation.screens.memorama

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcfamily.domain.model.GameRoom
import com.example.mcfamily.domain.model.MemoramaState
import com.example.mcfamily.domain.model.MEMORAMA_EMOJIS
import com.example.mcfamily.domain.repository.AuthRepository
import com.example.mcfamily.domain.repository.GameRepository
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MemoramaViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _room = MutableStateFlow<GameRoom?>(null)
    val room: StateFlow<GameRoom?> = _room.asStateFlow()

    private val _memState = MutableStateFlow<MemoramaState?>(null)
    val memState: StateFlow<MemoramaState?> = _memState.asStateFlow()

    val myId: String get() = authRepository.currentUserId ?: ""
    private var currentRoomId: String = ""

    fun init(roomId: String, isHost: Boolean) {
        this.currentRoomId = roomId

        viewModelScope.launch {
            gameRepository.observeRoom(roomId).collect { _room.value = it }
        }
        viewModelScope.launch {
            gameRepository.observeMemorama(roomId).collect { state ->
                if (state == null || state.cards.isEmpty()) {
                    // Solo el host inicializa
                    if (isHost) gameRepository.initMemorama(roomId)
                } else {
                    _memState.value = state
                }
            }
        }
    }

    fun flipCard(cardIndex: Int) {
        viewModelScope.launch {
            gameRepository.flipMemoramaCard(currentRoomId, cardIndex, myId)
        }
    }

    fun resetGame() {
        viewModelScope.launch {
            gameRepository.initMemorama(currentRoomId)
            FirebaseFirestore.getInstance()
                .collection("game_rooms").document(currentRoomId)
                .update(mapOf("status" to "PLAYING", "winnerId" to "", "currentTurn" to myId))
        }
    }

    fun leaveRoom() {
        viewModelScope.launch { gameRepository.leaveRoom(currentRoomId, myId) }
    }
}
