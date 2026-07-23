package com.example.mcfamily.presentation.screens.timbiriche

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcfamily.domain.model.GameRoom
import com.example.mcfamily.domain.model.TimbiricheState
import com.example.mcfamily.domain.repository.AuthRepository
import com.example.mcfamily.domain.repository.GameRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TimbiricheViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _room = MutableStateFlow<GameRoom?>(null)
    val room: StateFlow<GameRoom?> = _room.asStateFlow()

    private val _tmbState = MutableStateFlow<TimbiricheState?>(null)
    val tmbState: StateFlow<TimbiricheState?> = _tmbState.asStateFlow()

    val myId: String get() = authRepository.currentUserId ?: ""
    private var currentRoomId: String = ""
    private var isHost: Boolean = false

    fun init(roomId: String, isHost: Boolean) {
        this.currentRoomId = roomId
        this.isHost = isHost

        viewModelScope.launch {
            gameRepository.observeRoom(roomId).collect { _room.value = it }
        }
        viewModelScope.launch {
            gameRepository.observeTimbiriche(roomId).collect { state ->
                if (state == null) {
                    // Inicializar estado
                    FirebaseFirestore.getInstance()
                        .collection("game_rooms").document(roomId)
                        .collection("tmb").document("state")
                        .set(mapOf(
                            "lines" to List(40) { false },
                            "lineOwner" to List(40) { "" },
                            "boxOwner" to List(16) { "" },
                            "scoreHost" to 0,
                            "scoreGuest" to 0,
                            "winnerId" to ""
                        ), SetOptions.merge())
                } else {
                    _tmbState.value = state
                }
            }
        }
    }

    fun makeMove(lineIndex: Int) {
        viewModelScope.launch {
            gameRepository.makeTimbiricheMove(currentRoomId, lineIndex, myId, isHost)
        }
    }

    fun resetGame() {
        viewModelScope.launch {
            FirebaseFirestore.getInstance()
                .collection("game_rooms").document(currentRoomId)
                .collection("tmb").document("state")
                .set(mapOf(
                    "lines" to List(40) { false },
                    "lineOwner" to List(40) { "" },
                    "boxOwner" to List(16) { "" },
                    "scoreHost" to 0, "scoreGuest" to 0, "winnerId" to ""
                ))
            FirebaseFirestore.getInstance()
                .collection("game_rooms").document(currentRoomId)
                .update(mapOf("status" to "PLAYING", "winnerId" to "", "currentTurn" to myId))
        }
    }

    fun leaveRoom() {
        viewModelScope.launch { gameRepository.leaveRoom(currentRoomId, myId) }
    }
}
