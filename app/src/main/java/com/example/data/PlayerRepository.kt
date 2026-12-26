package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class PlayerRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeDiamondLedger(userId: String): Flow<List<DiamondLedgerEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user list." }
        val path = "users/$uid/diamond_ledger"
        emitAll(
            db.collection("users").document(uid).collection("diamond_ledger")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DiamondLedgerEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMatchHistory(userId: String): Flow<List<MatchRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user list." }
        val path = "users/$uid/match_history"
        emitAll(
            db.collection("users").document(uid).collection("match_history")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MatchRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(userId: String, defaultDisplayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val safeName = defaultDisplayName.trim().ifBlank { "Striker" }.take(50)
            val userRef = db.collection("users").document(uid)
            val ledgerRef = userRef.collection("diamond_ledger").document()

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                if (!snap.exists()) {
                    val profilePayload = mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "diamonds" to 50L,
                        "lifetimeDiamondsEarned" to 50L,
                        "matchesPlayed" to 0L,
                        "matchesWon" to 0L,
                        "totalEliminations" to 0L,
                        "cratesLooted" to 0L,
                        "loginStreak" to 0L,
                        "lastLoginDate" to "",
                        "equippedSkinId" to "skin_recruit",
                        "equippedAvatarId" to "avatar_rookie",
                        "ownedSkins" to listOf("skin_recruit"),
                        "ownedAvatars" to listOf("avatar_rookie"),
                        "claimedAchievements" to emptyList<String>(),
                        "boostDoubleDiamonds" to 0L,
                        "boostTitaniumVest" to 0L,
                        "boostRadarPulse" to 0L,
                        "boostRapidReload" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    val welcomeLedger = mapOf(
                        "userId" to uid,
                        "title" to "Welcome Recruit Drop",
                        "source" to "DAILY_LOGIN",
                        "amount" to 50L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    tx.set(userRef, profilePayload)
                    tx.set(ledgerRef, welcomeLedger)
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyLogin(userId: String): Result<Int> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val today = currentUtcDate()
            val yesterday = previousUtcDate()
            val userRef = db.collection("users").document(uid)
            val ledgerRef = userRef.collection("diamond_ledger").document()

            val rewardGranted = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val data = snap.data ?: throw IllegalStateException("Profile not found")
                val lastDate = data["lastLoginDate"] as? String ?: ""
                if (lastDate == today) {
                    throw IllegalStateException("Today's free daily diamonds have already been claimed.")
                }
                val currentStreak = (data["loginStreak"] as? Number)?.toInt() ?: 0
                val nextStreak = if (lastDate == yesterday) {
                    if (currentStreak >= 7) 1 else currentStreak + 1
                } else {
                    1
                }
                val reward = GameCatalog.dailyStreakRewards[(nextStreak - 1).coerceIn(0, 6)]
                val currentDiamonds = (data["diamonds"] as? Number)?.toLong() ?: 0L
                val lifetimeDiamonds = (data["lifetimeDiamondsEarned"] as? Number)?.toLong() ?: 0L

                tx.update(
                    userRef,
                    mapOf(
                        "diamonds" to currentDiamonds + reward,
                        "lifetimeDiamondsEarned" to lifetimeDiamonds + reward,
                        "loginStreak" to nextStreak.toLong(),
                        "lastLoginDate" to today,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    ledgerRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Daily Login Streak (Day $nextStreak)",
                        "source" to "DAILY_LOGIN",
                        "amount" to reward.toLong(),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                reward
            }.await()

            Result.success(rewardGranted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimAchievement(userId: String, achievement: AchievementDef): Result<Int> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val userRef = db.collection("users").document(uid)
            val ledgerRef = userRef.collection("diamond_ledger").document()

            val reward = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val profile = snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: throw IllegalStateException("Profile not found")

                if (profile.claimedAchievements.contains(achievement.id)) {
                    throw IllegalStateException("Achievement already claimed.")
                }
                val progress = achievement.progressSelector(profile)
                if (progress < achievement.target) {
                    throw IllegalStateException("Achievement milestone not yet reached.")
                }
                val updatedClaims = profile.claimedAchievements + achievement.id
                tx.update(
                    userRef,
                    mapOf(
                        "diamonds" to profile.diamonds + achievement.rewardDiamonds,
                        "lifetimeDiamondsEarned" to profile.lifetimeDiamondsEarned + achievement.rewardDiamonds,
                        "claimedAchievements" to updatedClaims,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    ledgerRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Achievement: ${achievement.title}",
                        "source" to "ACHIEVEMENT",
                        "amount" to achievement.rewardDiamonds.toLong(),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                achievement.rewardDiamonds
            }.await()

            Result.success(reward)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordMatchResult(
        userId: String,
        placement: Int,
        totalPlayers: Int,
        eliminations: Int,
        cratesLooted: Int,
        diamondsEarned: Int,
        survivalSeconds: Int,
        skinUsed: String,
        usedDoubleDiamonds: Boolean,
        usedTitaniumVest: Boolean,
        usedRadarPulse: Boolean,
        usedRapidReload: Boolean
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val userRef = db.collection("users").document(uid)
            val matchRef = userRef.collection("match_history").document()
            val ledgerRef = userRef.collection("diamond_ledger").document()

            val safePlacement = placement.coerceIn(1, 16)
            val safeTotalPlayers = totalPlayers.coerceIn(2, 16)
            val safeElims = eliminations.coerceIn(0, 30)
            val safeCrates = cratesLooted.coerceIn(0, 20)
            val safeDiamonds = diamondsEarned.coerceIn(0, 1000)
            val safeDuration = survivalSeconds.coerceIn(0, 3600)
            val isWin = safePlacement == 1

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val data = snap.data ?: throw IllegalStateException("Profile not found")

                val currentDiamonds = (data["diamonds"] as? Number)?.toLong() ?: 0L
                val lifetimeDiamonds = (data["lifetimeDiamondsEarned"] as? Number)?.toLong() ?: 0L
                val matchesPlayed = (data["matchesPlayed"] as? Number)?.toLong() ?: 0L
                val matchesWon = (data["matchesWon"] as? Number)?.toLong() ?: 0L
                val totalElims = (data["totalEliminations"] as? Number)?.toLong() ?: 0L
                val totalCrates = (data["cratesLooted"] as? Number)?.toLong() ?: 0L
                val bDouble = (data["boostDoubleDiamonds"] as? Number)?.toLong() ?: 0L
                val bVest = (data["boostTitaniumVest"] as? Number)?.toLong() ?: 0L
                val bRadar = (data["boostRadarPulse"] as? Number)?.toLong() ?: 0L
                val bRapid = (data["boostRapidReload"] as? Number)?.toLong() ?: 0L

                val nextDouble = if (usedDoubleDiamonds && bDouble > 0) bDouble - 1L else bDouble
                val nextVest = if (usedTitaniumVest && bVest > 0) bVest - 1L else bVest
                val nextRadar = if (usedRadarPulse && bRadar > 0) bRadar - 1L else bRadar
                val nextRapid = if (usedRapidReload && bRapid > 0) bRapid - 1L else bRapid

                tx.update(
                    userRef,
                    mapOf(
                        "diamonds" to currentDiamonds + safeDiamonds,
                        "lifetimeDiamondsEarned" to lifetimeDiamonds + safeDiamonds,
                        "matchesPlayed" to matchesPlayed + 1L,
                        "matchesWon" to matchesWon + if (isWin) 1L else 0L,
                        "totalEliminations" to totalElims + safeElims,
                        "cratesLooted" to totalCrates + safeCrates,
                        "boostDoubleDiamonds" to nextDouble,
                        "boostTitaniumVest" to nextVest,
                        "boostRadarPulse" to nextRadar,
                        "boostRapidReload" to nextRapid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                tx.set(
                    matchRef,
                    mapOf(
                        "userId" to uid,
                        "placement" to safePlacement.toLong(),
                        "totalPlayers" to safeTotalPlayers.toLong(),
                        "eliminations" to safeElims.toLong(),
                        "cratesLooted" to safeCrates.toLong(),
                        "diamondsEarned" to safeDiamonds.toLong(),
                        "survivalSeconds" to safeDuration.toLong(),
                        "skinUsed" to skinUsed.take(40),
                        "victory" to isWin,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                if (safeDiamonds > 0) {
                    val title = if (isWin) {
                        "Blaze Victory (#1) • $safeElims Elims"
                    } else {
                        "Match #$safePlacement/$safeTotalPlayers • $safeElims Elims"
                    }
                    tx.set(
                        ledgerRef,
                        mapOf(
                            "userId" to uid,
                            "title" to title.take(80),
                            "source" to "MATCH_REWARD",
                            "amount" to safeDiamonds.toLong(),
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseSkin(userId: String, skin: CosmeticSkin): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            require(skin.priceDiamonds > 0) { "Starter skin is already free." }
            val userRef = db.collection("users").document(uid)
            val ledgerRef = userRef.collection("diamond_ledger").document()

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val profile = snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: throw IllegalStateException("Profile not found")

                if (profile.ownedSkins.contains(skin.id)) {
                    throw IllegalStateException("You already own ${skin.name}.")
                }
                if (profile.diamonds < skin.priceDiamonds) {
                    throw IllegalStateException("Need ${skin.priceDiamonds - profile.diamonds} more free diamonds.")
                }

                tx.update(
                    userRef,
                    mapOf(
                        "diamonds" to profile.diamonds - skin.priceDiamonds,
                        "ownedSkins" to (profile.ownedSkins + skin.id).distinct(),
                        "equippedSkinId" to skin.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    ledgerRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Skin: ${skin.name}",
                        "source" to "SHOP_PURCHASE",
                        "amount" to (-skin.priceDiamonds).toLong(),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseAvatar(userId: String, avatar: ExclusiveAvatar): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            require(avatar.priceDiamonds > 0) { "Starter avatar is already free." }
            val userRef = db.collection("users").document(uid)
            val ledgerRef = userRef.collection("diamond_ledger").document()

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val profile = snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: throw IllegalStateException("Profile not found")

                if (profile.ownedAvatars.contains(avatar.id)) {
                    throw IllegalStateException("You already own ${avatar.name}.")
                }
                if (profile.diamonds < avatar.priceDiamonds) {
                    throw IllegalStateException("Need ${avatar.priceDiamonds - profile.diamonds} more free diamonds.")
                }

                tx.update(
                    userRef,
                    mapOf(
                        "diamonds" to profile.diamonds - avatar.priceDiamonds,
                        "ownedAvatars" to (profile.ownedAvatars + avatar.id).distinct(),
                        "equippedAvatarId" to avatar.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    ledgerRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Avatar: ${avatar.name}",
                        "source" to "SHOP_PURCHASE",
                        "amount" to (-avatar.priceDiamonds).toLong(),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseBooster(userId: String, booster: TemporaryBooster): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val userRef = db.collection("users").document(uid)
            val ledgerRef = userRef.collection("diamond_ledger").document()

            val fieldName = when (booster.id) {
                "boost_double_diamonds" -> "boostDoubleDiamonds"
                "boost_titanium_vest" -> "boostTitaniumVest"
                "boost_radar_pulse" -> "boostRadarPulse"
                "boost_rapid_reload" -> "boostRapidReload"
                else -> throw IllegalArgumentException("Unknown booster ID")
            }

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val data = snap.data ?: throw IllegalStateException("Profile not found")
                val diamonds = (data["diamonds"] as? Number)?.toLong() ?: 0L
                val existingCharges = (data[fieldName] as? Number)?.toLong() ?: 0L
                if (diamonds < booster.priceDiamonds) {
                    throw IllegalStateException("Need ${booster.priceDiamonds - diamonds} more free diamonds.")
                }
                if (existingCharges + booster.chargesGranted > 99L) {
                    throw IllegalStateException("Maximum booster charges reached (99).")
                }

                tx.update(
                    userRef,
                    mapOf(
                        "diamonds" to diamonds - booster.priceDiamonds,
                        fieldName to existingCharges + booster.chargesGranted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    ledgerRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Booster: ${booster.name} (+${booster.chargesGranted})",
                        "source" to "SHOP_PURCHASE",
                        "amount" to (-booster.priceDiamonds).toLong(),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipSkin(userId: String, skinId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "equippedSkinId" to skinId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipAvatar(userId: String, avatarId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "equippedAvatarId" to avatarId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDisplayName(userId: String, newName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val trimmed = newName.trim()
            require(trimmed.isNotEmpty() && trimmed.length <= 50) { "Callsign must be 1–50 characters." }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "displayName" to trimmed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    companion object {
        fun currentUtcDate(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            return sdf.format(Date())
        }

        fun previousUtcDate(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            val yesterdayMs = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
            return sdf.format(Date(yesterdayMs))
        }
    }
}
