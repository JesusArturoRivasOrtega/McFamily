package com.example.mcfamily.presentation.screens.tictactoe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcfamily.domain.model.GameRoom
import com.example.mcfamily.domain.model.TicTacToeState
import com.example.mcfamily.domain.repository.AuthRepository
import com.example.mcfamily.domain.repository.GameRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TicTacToeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _room = MutableStateFlow<GameRoom?>(null)
    val room: StateFlow<GameRoom?> = _room.asStateFlow()

    private val _tttState = MutableStateFlow<TicTacToeState?>(null)
    val tttState: StateFlow<TicTacToeState?> = _tttState.asStateFlow()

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
            gameRepository.observeTicTacToe(roomId).collect { state ->
                if (state == null) {
                    // Inicializar tablero vacío si no existe
                    gameRepository.makeTicTacToeMove(roomId, -1, myId, "")
                    // Crear estado inicial en Firestore directamente
                    _tttState.value = TicTacToeState(roomId = roomId)
                } else {
                    _tttState.value = state
                }
            }
        }
    }

    fun makeMove(index: Int, symbol: String) {
        if (index < 0) return
        viewModelScope.launch {
            gameRepository.makeTicTacToeMove(currentRoomId, index, myId, symbol)
        }
    }

    fun resetGame() {
        viewModelScope.launch {
            // Resetear tablero en Firestore
            val stateRef = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("game_rooms")
                .document(currentRoomId)
                .collection("ttt")
                .document("state")
            stateRef.set(mapOf(
                "board" to List(9) { "" },
                "winnerId" to "",
                "winLine" to emptyList<Int>()
            )).addOnSuccessListener {
                com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("game_rooms")
                    .document(currentRoomId)
                    .update(mapOf(
                        "currentTurn" to myId,
                        "status" to "PLAYING",
                        "winnerId" to ""
                    ))
            }
        }
    }

    fun leaveRoom() {
        viewModelScope.launch {
            gameRepository.leaveRoom(currentRoomId, myId)
        }
    }
}
