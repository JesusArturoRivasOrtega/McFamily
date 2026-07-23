package com.example.mcfamily.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.example.mcfamily.domain.model.*
import com.example.mcfamily.domain.repository.GameRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class GameRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : GameRepository {

    private val rooms get() = firestore.collection("game_rooms")
    private fun tttCol(roomId: String) = rooms.document(roomId).collection("ttt")
    private fun tmbCol(roomId: String) = rooms.document(roomId).collection("tmb")
    private fun memCol(roomId: String) = rooms.document(roomId).collection("mem")

    // ── Helpers ──

    private fun generateCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..4).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }

    // ── Sala ──

    override suspend fun createRoom(hostId: String, hostName: String, gameType: GameType): Result<GameRoom> {
        return try {
            val code = generateCode()
            val docRef = rooms.document()
            val room = GameRoom(
                id = docRef.id, code = code, gameType = gameType,
                hostId = hostId, hostName = hostName,
                status = GameStatus.WAITING, currentTurn = hostId
            )
            docRef.set(roomToMap(room)).await()
            Result.success(room)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun joinRoom(code: String, guestId: String, guestName: String): Result<GameRoom> {
        return try {
            val snap = rooms.whereEqualTo("code", code)
                .whereEqualTo("status", "WAITING").get().await()
            if (snap.isEmpty) return Result.failure(Exception("Sala no encontrada o ya iniciada"))
            val doc = snap.documents.first()
            val updates = mapOf(
                "guestId" to guestId,
                "guestName" to guestName,
                "status" to "PLAYING"
            )
            doc.reference.update(updates).await()
            val room = mapToRoom(doc.id, doc.data!!)
                .copy(guestId = guestId, guestName = guestName, status = GameStatus.PLAYING)
            Result.success(room)
        } catch (e: Exception) { Result.failure(e) }
    }

    override fun observeRoom(roomId: String): Flow<GameRoom?> = callbackFlow {
        val listener = rooms.document(roomId).addSnapshotListener { snap, err ->
            if (err != null) { close(err); return@addSnapshotListener }
            val room = snap?.data?.let { mapToRoom(snap.id, it) }
            trySend(room)
        }
        awaitClose { listener.remove() }
    }

    override suspend fun leaveRoom(roomId: String, userId: String): Result<Unit> {
        return try {
            rooms.document(roomId).update("status", "FINISHED").await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // ── Tic-Tac-Toe ──

    override fun observeTicTacToe(roomId: String): Flow<TicTacToeState?> = callbackFlow {
        val listener = tttCol(roomId).document("state").addSnapshotListener { snap, err ->
            if (err != null) { close(err); return@addSnapshotListener }
            val data = snap?.data ?: run { trySend(null); return@addSnapshotListener }
            @Suppress("UNCHECKED_CAST")
            val board = (data["board"] as? List<String>) ?: List(9) { "" }
            @Suppress("UNCHECKED_CAST")
            val winLine = (data["winLine"] as? List<Long>)?.map { it.toInt() } ?: emptyList()
            trySend(TicTacToeState(
                roomId = roomId,
                board = board,
                winnerId = data["winnerId"] as? String ?: "",
                winLine = winLine
            ))
        }
        awaitClose { listener.remove() }
    }

    override suspend fun makeTicTacToeMove(roomId: String, index: Int, userId: String, symbol: String): Result<Unit> {
        return try {
            val stateRef = tttCol(roomId).document("state")
            firestore.runTransaction { tx ->
                val snap = tx.get(stateRef)
                @Suppress("UNCHECKED_CAST")
                val board = ((snap.data?.get("board") as? List<String>) ?: List(9) { "" }).toMutableList()
                if (board[index].isNotEmpty()) throw Exception("Celda ocupada")
                board[index] = symbol

                val winner = checkTTTWinner(board)
                val isDraw = winner == null && board.none { it.isEmpty() }
                val winnerId = when {
                    winner != null -> userId
                    isDraw -> "DRAW"
                    else -> ""
                }

                // cambiar turno en room
                val roomSnap = tx.get(rooms.document(roomId))
                val roomData = roomSnap.data ?: mapOf<String, Any>()
                val hostId = roomData["hostId"] as? String ?: ""
                val guestId = roomData["guestId"] as? String ?: ""
                val nextTurn = if (userId == hostId) guestId else hostId

                tx.set(stateRef, mapOf(
                    "board" to board,
                    "winnerId" to winnerId,
                    "winLine" to (checkTTTWinLine(board) ?: emptyList<Int>())
                ), SetOptions.merge())

                if (winnerId.isEmpty()) {
                    tx.update(rooms.document(roomId), "currentTurn", nextTurn)
                } else {
                    tx.update(rooms.document(roomId), mapOf(
                        "winnerId" to winnerId,
                        "status" to "FINISHED"
                    ))
                }
            }.await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    private fun checkTTTWinner(board: List<String>): String? {
        val lines = listOf(
            listOf(0,1,2), listOf(3,4,5), listOf(6,7,8),
            listOf(0,3,6), listOf(1,4,7), listOf(2,5,8),
            listOf(0,4,8), listOf(2,4,6)
        )
        for (line in lines) {
            val s = board[line[0]]
            if (s.isNotEmpty() && s == board[line[1]] && s == board[line[2]]) return s
        }
        return null
    }

    private fun checkTTTWinLine(board: List<String>): List<Int>? {
        val lines = listOf(
            listOf(0,1,2), listOf(3,4,5), listOf(6,7,8),
            listOf(0,3,6), listOf(1,4,7), listOf(2,5,8),
            listOf(0,4,8), listOf(2,4,6)
        )
        for (line in lines) {
            val s = board[line[0]]
            if (s.isNotEmpty() && s == board[line[1]] && s == board[line[2]]) return line
        }
        return null
    }

    // ── Timbiriche ──

    override fun observeTimbiriche(roomId: String): Flow<TimbiricheState?> = callbackFlow {
        val listener = tmbCol(roomId).document("state").addSnapshotListener { snap, err ->
            if (err != null) { close(err); return@addSnapshotListener }
            val data = snap?.data ?: run { trySend(null); return@addSnapshotListener }
            @Suppress("UNCHECKED_CAST")
            val lines = (data["lines"] as? List<Boolean>) ?: List(40) { false }
            @Suppress("UNCHECKED_CAST")
            val lineOwner = (data["lineOwner"] as? List<String>) ?: List(40) { "" }
            @Suppress("UNCHECKED_CAST")
            val boxOwner = (data["boxOwner"] as? List<String>) ?: List(16) { "" }
            trySend(TimbiricheState(
                roomId = roomId,
                lines = lines, lineOwner = lineOwner, boxOwner = boxOwner,
                scoreHost = (data["scoreHost"] as? Long)?.toInt() ?: 0,
                scoreGuest = (data["scoreGuest"] as? Long)?.toInt() ?: 0,
                winnerId = data["winnerId"] as? String ?: ""
            ))
        }
        awaitClose { listener.remove() }
    }

    override suspend fun makeTimbiricheMove(roomId: String, lineIndex: Int, userId: String, isHost: Boolean): Result<Unit> {
        return try {
            val stateRef = tmbCol(roomId).document("state")
            firestore.runTransaction { tx ->
                val snap = tx.get(stateRef)
                val data = snap.data ?: mapOf<String, Any>()
                @Suppress("UNCHECKED_CAST")
                val lines = ((data["lines"] as? List<Boolean>) ?: List(40) { false }).toMutableList()
                @Suppress("UNCHECKED_CAST")
                val lineOwner = ((data["lineOwner"] as? List<String>) ?: List(40) { "" }).toMutableList()
                @Suppress("UNCHECKED_CAST")
                val boxOwner = ((data["boxOwner"] as? List<String>) ?: List(16) { "" }).toMutableList()
                var scoreHost = (data["scoreHost"] as? Long)?.toInt() ?: 0
                var scoreGuest = (data["scoreGuest"] as? Long)?.toInt() ?: 0

                if (lines[lineIndex]) throw Exception("Línea ya trazada")
                lines[lineIndex] = true
                lineOwner[lineIndex] = userId

                // revisar cajas completadas
                var boxClosed = false
                for (row in 0..3) {
                    for (col in 0..3) {
                        val boxIdx = row * 4 + col
                        if (boxOwner[boxIdx].isNotEmpty()) continue
                        val top = row * 4 + col          // línea horizontal superior
                        val bottom = (row + 1) * 4 + col // línea horizontal inferior
                        val left = 20 + row * 5 + col    // línea vertical izquierda
                        val right = 20 + row * 5 + col + 1 // línea vertical derecha
                        if (lines[top] && lines[bottom] && lines[left] && lines[right]) {
                            boxOwner[boxIdx] = userId
                            boxClosed = true
                            if (isHost) scoreHost++ else scoreGuest++
                        }
                    }
                }

                val roomSnap = tx.get(rooms.document(roomId))
                val roomData = roomSnap.data ?: mapOf<String, Any>()
                val hostId = roomData["hostId"] as? String ?: ""
                val guestId = roomData["guestId"] as? String ?: ""

                // si cerró caja, el mismo jugador vuelve a jugar
                val nextTurn = if (boxClosed) userId
                else if (userId == hostId) guestId else hostId

                val allClosed = boxOwner.none { it.isEmpty() }
                val winnerId = if (allClosed) {
                    when {
                        scoreHost > scoreGuest -> hostId
                        scoreGuest > scoreHost -> guestId
                        else -> "DRAW"
                    }
                } else ""

                tx.set(stateRef, mapOf(
                    "lines" to lines,
                    "lineOwner" to lineOwner,
                    "boxOwner" to boxOwner,
                    "scoreHost" to scoreHost,
                    "scoreGuest" to scoreGuest,
                    "winnerId" to winnerId
                ), SetOptions.merge())

                if (winnerId.isEmpty()) {
                    tx.update(rooms.document(roomId), "currentTurn", nextTurn)
                } else {
                    tx.update(rooms.document(roomId), mapOf(
                        "winnerId" to winnerId,
                        "status" to "FINISHED"
                    ))
                }
            }.await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // ── Memorama ──

    override fun observeMemorama(roomId: String): Flow<MemoramaState?> = callbackFlow {
        val listener = memCol(roomId).document("state").addSnapshotListener { snap, err ->
            if (err != null) { close(err); return@addSnapshotListener }
            val data = snap?.data ?: run { trySend(null); return@addSnapshotListener }
            @Suppress("UNCHECKED_CAST")
            val rawCards = (data["cards"] as? List<Map<String, Any>>) ?: emptyList()
            val cards = rawCards.mapIndexed { i, m ->
                MemoramaCard(
                    id = i,
                    emoji = m["emoji"] as? String ?: "",
                    pairId = (m["pairId"] as? Long)?.toInt() ?: 0,
                    isFlipped = m["isFlipped"] as? Boolean ?: false,
                    isMatched = m["isMatched"] as? Boolean ?: false,
                    matchedBy = m["matchedBy"] as? String ?: ""
                )
            }
            @Suppress("UNCHECKED_CAST")
            val flipped = (data["flippedIndices"] as? List<Long>)?.map { it.toInt() } ?: emptyList()
            trySend(MemoramaState(
                roomId = roomId,
                cards = cards,
                flippedIndices = flipped,
                scoreHost = (data["scoreHost"] as? Long)?.toInt() ?: 0,
                scoreGuest = (data["scoreGuest"] as? Long)?.toInt() ?: 0,
                lastFlippedBy = data["lastFlippedBy"] as? String ?: "",
                winnerId = data["winnerId"] as? String ?: "",
                isProcessing = data["isProcessing"] as? Boolean ?: false
            ))
        }
        awaitClose { listener.remove() }
    }

    override suspend fun initMemorama(roomId: String): Result<Unit> {
        return try {
            val emojis = MEMORAMA_EMOJIS.take(8)
            val pairs = (emojis + emojis).shuffled()
            val cards = pairs.mapIndexed { i, emoji ->
                mapOf("emoji" to emoji, "pairId" to emojis.indexOf(emoji),
                    "isFlipped" to false, "isMatched" to false, "matchedBy" to "")
            }
            memCol(roomId).document("state").set(mapOf(
                "cards" to cards, "flippedIndices" to emptyList<Int>(),
                "scoreHost" to 0, "scoreGuest" to 0,
                "lastFlippedBy" to "", "winnerId" to "", "isProcessing" to false
            )).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun flipMemoramaCard(roomId: String, cardIndex: Int, userId: String): Result<Unit> {
        return try {
            val stateRef = memCol(roomId).document("state")
            firestore.runTransaction { tx ->
                val snap = tx.get(stateRef)
                val data = snap.data ?: mapOf<String, Any>()
                @Suppress("UNCHECKED_CAST")
                val rawCards = (data["cards"] as? List<Map<String, Any>>) ?: return@runTransaction
                val cards = rawCards.map { it.toMutableMap() }
                @Suppress("UNCHECKED_CAST")
                val flipped = ((data["flippedIndices"] as? List<Long>)?.map { it.toInt() } ?: emptyList()).toMutableList()
                val isProcessing = data["isProcessing"] as? Boolean ?: false

                if (isProcessing) throw Exception("Espera")
                val card = cards[cardIndex]
                if (card["isMatched"] as? Boolean == true) throw Exception("Ya emparejada")
                if (card["isFlipped"] as? Boolean == true) throw Exception("Ya volteada")
                if (flipped.size >= 2) throw Exception("Máximo 2")

                cards[cardIndex]["isFlipped"] = true
                flipped.add(cardIndex)

                var scoreHost = (data["scoreHost"] as? Long)?.toInt() ?: 0
                var scoreGuest = (data["scoreGuest"] as? Long)?.toInt() ?: 0
                var newFlipped = flipped.toList()
                var newProcessing = false
                var winnerId = data["winnerId"] as? String ?: ""

                if (flipped.size == 2) {
                    val a = cards[flipped[0]]
                    val b = cards[flipped[1]]
                    if (a["pairId"] == b["pairId"]) {
                        // Match!
                        cards[flipped[0]]["isMatched"] = true
                        cards[flipped[1]]["isMatched"] = true
                        cards[flipped[0]]["matchedBy"] = userId
                        cards[flipped[1]]["matchedBy"] = userId
                        newFlipped = emptyList()
                        val roomSnap = tx.get(rooms.document(roomId))
                        val hostId = roomSnap.data?.get("hostId") as? String ?: ""
                        if (userId == hostId) scoreHost++ else scoreGuest++

                        val allMatched = cards.all { it["isMatched"] as? Boolean == true }
                        if (allMatched) {
                            val hId = roomSnap.data?.get("hostId") as? String ?: ""
                            val gId = roomSnap.data?.get("guestId") as? String ?: ""
                            winnerId = when {
                                scoreHost > scoreGuest -> hId
                                scoreGuest > scoreHost -> gId
                                else -> "DRAW"
                            }
                            tx.update(rooms.document(roomId), mapOf(
                                "winnerId" to winnerId, "status" to "FINISHED"
                            ))
                        }
                    } else {
                        // No match → procesar volteo inverso en cliente con delay
                        newProcessing = true
                    }
                }

                // cambiar turno si no fue match
                if (newFlipped.isEmpty() && !newProcessing) {
                    val roomSnap = tx.get(rooms.document(roomId))
                    val hostId = roomSnap.data?.get("hostId") as? String ?: ""
                    val guestId = roomSnap.data?.get("guestId") as? String ?: ""
                    val nextTurn = if (userId == hostId) guestId else hostId
                    if (winnerId.isEmpty()) tx.update(rooms.document(roomId), "currentTurn", nextTurn)
                }

                tx.set(stateRef, mapOf(
                    "cards" to cards,
                    "flippedIndices" to newFlipped,
                    "scoreHost" to scoreHost,
                    "scoreGuest" to scoreGuest,
                    "lastFlippedBy" to userId,
                    "winnerId" to winnerId,
                    "isProcessing" to newProcessing
                ), SetOptions.merge())
            }.await()

            // Si isProcessing=true, esperamos 1.2s y volteamos de regreso
            val snap = stateRef.get().await()
            if (snap.data?.get("isProcessing") == true) {
                kotlinx.coroutines.delay(1200)
                firestore.runTransaction { tx ->
                    val s = tx.get(stateRef)
                    val d = s.data ?: return@runTransaction
                    @Suppress("UNCHECKED_CAST")
                    val flippedIdx = (d["flippedIndices"] as? List<Long>)?.map { it.toInt() } ?: return@runTransaction
                    @Suppress("UNCHECKED_CAST")
                    val rawCards = (d["cards"] as? List<Map<String, Any>>) ?: return@runTransaction
                    val cards = rawCards.map { it.toMutableMap() }
                    for (i in flippedIdx) {
                        if (cards[i]["isMatched"] as? Boolean != true) {
                            cards[i]["isFlipped"] = false
                        }
                    }
                    val roomSnap = tx.get(rooms.document(roomId))
                    val hostId = roomSnap.data?.get("hostId") as? String ?: ""
                    val guestId = roomSnap.data?.get("guestId") as? String ?: ""
                    val nextTurn = if (userId == hostId) guestId else hostId
                    tx.update(rooms.document(roomId), "currentTurn", nextTurn)
                    tx.set(stateRef, mapOf(
                        "cards" to cards, "flippedIndices" to emptyList<Int>(),
                        "isProcessing" to false
                    ), SetOptions.merge())
                }.await()
            }
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // ── Mappers ──

    private fun roomToMap(room: GameRoom): Map<String, Any> = mapOf(
        "code" to room.code,
        "gameType" to room.gameType.name,
        "hostId" to room.hostId,
        "hostName" to room.hostName,
        "guestId" to room.guestId,
        "guestName" to room.guestName,
        "status" to room.status.name,
        "currentTurn" to room.currentTurn,
        "winnerId" to room.winnerId,
        "createdAt" to room.createdAt
    )

    private fun mapToRoom(id: String, d: Map<String, Any>): GameRoom = GameRoom(
        id = id,
        code = d["code"] as? String ?: "",
        gameType = try { GameType.valueOf(d["gameType"] as? String ?: "") } catch (_: Exception) { GameType.TIC_TAC_TOE },
        hostId = d["hostId"] as? String ?: "",
        hostName = d["hostName"] as? String ?: "",
        guestId = d["guestId"] as? String ?: "",
        guestName = d["guestName"] as? String ?: "",
        status = try { GameStatus.valueOf(d["status"] as? String ?: "") } catch (_: Exception) { GameStatus.WAITING },
        currentTurn = d["currentTurn"] as? String ?: "",
        winnerId = d["winnerId"] as? String ?: "",
        createdAt = (d["createdAt"] as? Long) ?: System.currentTimeMillis()
    )
}
