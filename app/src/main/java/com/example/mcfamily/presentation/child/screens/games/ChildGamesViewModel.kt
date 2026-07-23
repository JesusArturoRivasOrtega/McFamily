package com.example.mcfamily.presentation.child.screens.games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcfamily.domain.model.GameRoom
import com.example.mcfamily.domain.model.GameStatus
import com.example.mcfamily.domain.model.GameType
import com.example.mcfamily.domain.repository.AuthRepository
import com.example.mcfamily.domain.repository.FamilyRepository
import com.example.mcfamily.domain.repository.GameRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChildGamesUiState(
    val selectedGame: GameType? = null,
    val waitingRoom: GameRoom?  = null,
    val createdRoom: GameRoom?  = null,
    val joinedRoom: GameRoom?   = null,
    val showJoinDialog: Boolean = false,
    val joinCode: String        = "",
    val isLoading: Boolean      = false,
    val error: String?          = null
)

@HiltViewModel
class ChildGamesViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val familyRepository: FamilyRepository,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChildGamesUiState())
    val uiState: StateFlow<ChildGamesUiState> = _uiState.asStateFlow()

    private var userName: String = "Jugador"

    init {
        loadUserName()
    }

    private fun loadUserName() {
        val userId = authRepository.currentUserId ?: return
        viewModelScope.launch {
            familyRepository.getFamilyProfile(userId).collect { profile ->
                userName = profile?.familyName ?: "Jugador"
            }
        }
    }

    fun selectGame(gameType: GameType) {
        _uiState.update { it.copy(selectedGame = gameType, error = null) }
    }

    fun createRoom() {
        val userId = authRepository.currentUserId ?: return
        val game   = _uiState.value.selectedGame ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            gameRepository.createRoom(userId, userName, game)
                .onSuccess { room ->
                    if (game == GameType.MEMORAMA) gameRepository.initMemorama(room.id)
                    _uiState.update { it.copy(isLoading = false, waitingRoom = room) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun observeWaitingRoom(roomId: String, onReady: (GameRoom) -> Unit) {
        viewModelScope.launch {
            gameRepository.observeRoom(roomId).collect { room ->
                if (room != null && room.status == GameStatus.PLAYING && room.guestId.isNotEmpty()) {
                    onReady(room)
                }
            }
        }
    }

    fun showJoinDialog()  { _uiState.update { it.copy(showJoinDialog = true,  error = null) } }
    fun hideJoinDialog()  { _uiState.update { it.copy(showJoinDialog = false, joinCode = "", error = null) } }
    fun updateJoinCode(c: String) { _uiState.update { it.copy(joinCode = c, error = null) } }

    fun joinRoom() {
        val userId = authRepository.currentUserId ?: return
        val code   = _uiState.value.joinCode
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            gameRepository.joinRoom(code, userId, userName)
                .onSuccess { room ->
                    _uiState.update { it.copy(isLoading = false, showJoinDialog = false, joinedRoom = room) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message ?: "Error al unirse") }
                }
        }
    }

    fun clearRoom() {
        _uiState.update { it.copy(createdRoom = null, joinedRoom = null, waitingRoom = null) }
    }
}
