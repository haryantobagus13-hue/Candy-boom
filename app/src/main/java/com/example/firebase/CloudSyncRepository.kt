package com.example.firebase

import android.content.Context
import com.example.R
import com.example.model.GameContent
import com.example.model.PlayerData
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    suspend fun fetchCloudProgress(): Result<CloudUserProgress?> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            val progress = if (snapshot.exists()) {
                snapshot.toObject(
                    CloudUserProgress::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
            } else null
            Result.success(progress)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun uploadProgressAndLeaderboard(
        data: PlayerData,
        fallbackDisplayName: String? = null,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val rawName = data.avatar.displayName.trim()
                .ifBlank { fallbackDisplayName?.trim().orEmpty() }
                .ifBlank { "Pemain" }
                .take(20)

            val boundedCoins = data.coins.coerceIn(0, 10_000_000)
            val boundedTotalCoins = data.totalCoinsEarned.coerceIn(0, 100_000_000)
            val boundedLevel = data.highestUnlockedLevel.coerceIn(1, 1000)
            val boundedStars = data.totalStars.coerceIn(0, 3010)
            val boundedBestScore = data.bestScore.coerceIn(0, 100_000_000)

            val userDocRef = db.collection("users").document(uid)
            docPath = userDocRef.path
            val userExists = userDocRef.get().await().exists()

            if (userExists) {
                val updateMap = mapOf(
                    "displayName" to rawName,
                    "coins" to boundedCoins,
                    "totalCoinsEarned" to boundedTotalCoins,
                    "highestUnlockedLevel" to boundedLevel,
                    "totalStars" to boundedStars,
                    "bestScore" to boundedBestScore,
                    "hammers" to data.hammers.coerceIn(0, 9999),
                    "bombs" to data.bombs.coerceIn(0, 9999),
                    "extraMovesBoosters" to data.extraMovesBoosters.coerceIn(0, 9999),
                    "shuffles" to data.shuffles.coerceIn(0, 9999),
                    "winStreak" to data.winStreak.coerceIn(0, 10_000),
                    "bestWinStreak" to data.bestWinStreak.coerceIn(0, 10_000),
                    "totalPops" to data.totalPops.coerceIn(0, 100_000_000),
                    "maxCombo" to data.maxCombo.coerceIn(0, 1000),
                    "avatarHat" to data.avatar.hat.name,
                    "avatarAccessory" to data.avatar.accessory.name,
                    "avatarFrame" to data.avatar.frame.name,
                    "avatarAura" to data.avatar.aura.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                userDocRef.update(updateMap).await()
            } else {
                val createMap = mapOf(
                    "userId" to uid,
                    "displayName" to rawName,
                    "coins" to boundedCoins,
                    "totalCoinsEarned" to boundedTotalCoins,
                    "highestUnlockedLevel" to boundedLevel,
                    "totalStars" to boundedStars,
                    "bestScore" to boundedBestScore,
                    "hammers" to data.hammers.coerceIn(0, 9999),
                    "bombs" to data.bombs.coerceIn(0, 9999),
                    "extraMovesBoosters" to data.extraMovesBoosters.coerceIn(0, 9999),
                    "shuffles" to data.shuffles.coerceIn(0, 9999),
                    "winStreak" to data.winStreak.coerceIn(0, 10_000),
                    "bestWinStreak" to data.bestWinStreak.coerceIn(0, 10_000),
                    "totalPops" to data.totalPops.coerceIn(0, 100_000_000),
                    "maxCombo" to data.maxCombo.coerceIn(0, 1000),
                    "avatarHat" to data.avatar.hat.name,
                    "avatarAccessory" to data.avatar.accessory.name,
                    "avatarFrame" to data.avatar.frame.name,
                    "avatarAura" to data.avatar.aura.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                userDocRef.set(createMap).await()
            }

            // Upsert non-PII public leaderboard entry
            val lbDocRef = db.collection("leaderboard").document(uid)
            docPath = lbDocRef.path
            val lbExists = lbDocRef.get().await().exists()

            if (lbExists) {
                lbDocRef.update(
                    mapOf(
                        "displayName" to rawName,
                        "bestScore" to boundedBestScore,
                        "totalStars" to boundedStars,
                        "highestLevel" to boundedLevel,
                        "avatarHat" to data.avatar.hat.name,
                        "avatarFrame" to data.avatar.frame.name,
                        "avatarAura" to data.avatar.aura.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                lbDocRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to rawName,
                        "bestScore" to boundedBestScore,
                        "totalStars" to boundedStars,
                        "highestLevel" to boundedLevel,
                        "avatarHat" to data.avatar.hat.name,
                        "avatarFrame" to data.avatar.frame.name,
                        "avatarAura" to data.avatar.aura.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            // Upsert non-PII Time Attack 60s leaderboard entry when player has scored
            if (data.timeAttackBestScore > 0) {
                val taDocRef = db.collection("timeAttack").document(uid)
                docPath = taDocRef.path
                val taExists = taDocRef.get().await().exists()
                val taBest = data.timeAttackBestScore.coerceIn(0, 100_000_000)
                if (taExists) {
                    taDocRef.update(
                        mapOf(
                            "displayName" to rawName,
                            "bestScore" to taBest,
                            "avatarHat" to data.avatar.hat.name,
                            "avatarFrame" to data.avatar.frame.name,
                            "avatarAura" to data.avatar.aura.name,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                } else {
                    taDocRef.set(
                        mapOf(
                            "userId" to uid,
                            "displayName" to rawName,
                            "bestScore" to taBest,
                            "avatarHat" to data.avatar.hat.name,
                            "avatarFrame" to data.avatar.frame.name,
                            "avatarAura" to data.avatar.aura.name,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }

            // Upsert non-PII Weekly leaderboard entry when player has scored this week
            if (data.weeklyScore > 0) {
                val weekKey = data.weeklyKey.ifBlank { GameContent.currentWeekKey() }
                val wkDocRef = db.collection("weekly").document(weekKey).collection("entries").document(uid)
                docPath = wkDocRef.path
                val wkExists = wkDocRef.get().await().exists()
                val wkBest = data.weeklyScore.coerceIn(0, 100_000_000)
                if (wkExists) {
                    wkDocRef.update(
                        mapOf(
                            "displayName" to rawName,
                            "bestScore" to wkBest,
                            "avatarHat" to data.avatar.hat.name,
                            "avatarFrame" to data.avatar.frame.name,
                            "avatarAura" to data.avatar.aura.name,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                } else {
                    wkDocRef.set(
                        mapOf(
                            "userId" to uid,
                            "weekKey" to weekKey,
                            "displayName" to rawName,
                            "bestScore" to wkBest,
                            "avatarHat" to data.avatar.hat.name,
                            "avatarFrame" to data.avatar.frame.name,
                            "avatarAura" to data.avatar.aura.name,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeWeeklyLeaderboard(weekKey: String = GameContent.currentWeekKey()): Flow<List<CloudLeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "weekly/$weekKey/entries"
        emitAll(
            db.collection("weekly").document(weekKey).collection("entries")
                .orderBy("bestScore", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudLeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTimeAttackLeaderboard(): Flow<List<CloudLeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "timeAttack"
        emitAll(
            db.collection(path)
                .orderBy("bestScore", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudLeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeGlobalLeaderboard(): Flow<List<CloudLeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .orderBy("bestScore", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudLeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }
}
