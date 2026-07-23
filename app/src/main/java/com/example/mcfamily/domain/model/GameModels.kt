package com.example.mcfamily.domain.model

import com.google.firebase.Timestamp

// ── Tipos de juego ──

enum class GameType(val label: String, val emoji: String) {
    TIC_TAC_TOE("Gato", "❌"),
    TIMBIRICHE("Timbiriche", "🔲"),
    MEMORAMA("Memorama", "🃏")
}

enum class GameStatus {
    WAITING,    // esperando segundo jugador
    PLAYING,    // en curso
    FINISHED    // terminado
}

// ── Sala de juego (compartida entre jugadores) ──

data class GameRoom(
    val id: String = "",
    val code: String = "",               // código de 4 letras para unirse
    val gameType: GameType = GameType.TIC_TAC_TOE,
    val hostId: String = "",             // quien creó la sala
    val guestId: String = "",            // quien se unió
    val hostName: String = "",
    val guestName: String = "",
    val status: GameStatus = GameStatus.WAITING,
    val currentTurn: String = "",        // userId de quien juega
    val winnerId: String = "",           // userId ganador, "DRAW" si empate
    val createdAt: Long = System.currentTimeMillis()
)

// ── Tic-Tac-Toe ──

data class TicTacToeState(
    val roomId: String = "",
    // board[0..8]: "" | "X" | "O"
    val board: List<String> = List(9) { "" },
    val winnerId: String = "",           // userId o "DRAW" o ""
    val winLine: List<Int> = emptyList() // índices de la línea ganadora
)

// ── Timbiriche (Dots & Boxes) ──
// Grid 4x4 cajas → 5x5 puntos
// Líneas horizontales: (row 0..4, col 0..3) → 20 líneas → índices 0-19
// Líneas verticales:   (row 0..3, col 0..4) → 20 líneas → índices 20-39

data class TimbiricheState(
    val roomId: String = "",
    val lines: List<Boolean> = List(40) { false },   // true = línea trazada
    val lineOwner: List<String> = List(40) { "" },   // userId que trazó la línea
    val boxOwner: List<String> = List(16) { "" },    // userId dueño de cada caja
    val scoreHost: Int = 0,
    val scoreGuest: Int = 0,
    val winnerId: String = ""
)

// ── Memorama ──

data class MemoramaCard(
    val id: Int = 0,
    val emoji: String = "",
    val pairId: Int = 0,    // 2 cartas comparten el mismo pairId
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false,
    val matchedBy: String = ""  // userId
)

data class MemoramaState(
    val roomId: String = "",
    val cards: List<MemoramaCard> = emptyList(),
    val flippedIndices: List<Int> = emptyList(),  // máx 2 a la vez
    val scoreHost: Int = 0,
    val scoreGuest: Int = 0,
    val lastFlippedBy: String = "",
    val winnerId: String = "",
    val isProcessing: Boolean = false  // esperando animación de volteo
)

// Emojis disponibles para memorama (16 pares = 32 cartas)
val MEMORAMA_EMOJIS = listOf(
    "🐶","🐱","🐸","🦊","🐼","🦁","🐯","🐨",
    "🌸","🌺","🍕","🍦","⭐","🎈","🎁","🚀"
)
