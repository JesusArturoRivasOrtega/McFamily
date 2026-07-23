package com.example.mcfamily.domain.repository

import com.example.mcfamily.domain.model.*
import kotlinx.coroutines.flow.Flow

interface GameRepository {

    // ── Sala ──
    suspend fun createRoom(hostId: String, hostName: String, gameType: GameType): Result<GameRoom>
    suspend fun joinRoom(code: String, guestId: String, guestName: String): Result<GameRoom>
    fun observeRoom(roomId: String): Flow<GameRoom?>
    suspend fun leaveRoom(roomId: String, userId: String): Result<Unit>

    // ── Tic-Tac-Toe ──
    fun observeTicTacToe(roomId: String): Flow<TicTacToeState?>
    suspend fun makeTicTacToeMove(roomId: String, index: Int, userId: String, symbol: String): Result<Unit>

    // ── Timbiriche ──
    fun observeTimbiriche(roomId: String): Flow<TimbiricheState?>
    suspend fun makeTimbiricheMove(roomId: String, lineIndex: Int, userId: String, isHost: Boolean): Result<Unit>

    // ── Memorama ──
    fun observeMemorama(roomId: String): Flow<MemoramaState?>
    suspend fun flipMemoramaCard(roomId: String, cardIndex: Int, userId: String): Result<Unit>
    suspend fun initMemorama(roomId: String): Result<Unit>
}
