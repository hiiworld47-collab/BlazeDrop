package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Striker",
    val diamonds: Long = 50L,
    val lifetimeDiamondsEarned: Long = 50L,
    val matchesPlayed: Long = 0L,
    val matchesWon: Long = 0L,
    val totalEliminations: Long = 0L,
    val cratesLooted: Long = 0L,
    val loginStreak: Long = 0L,
    val lastLoginDate: String = "",
    val equippedSkinId: String = "skin_recruit",
    val equippedAvatarId: String = "avatar_rookie",
    val ownedSkins: List<String> = listOf("skin_recruit"),
    val ownedAvatars: List<String> = listOf("avatar_rookie"),
    val claimedAchievements: List<String> = emptyList(),
    val boostDoubleDiamonds: Long = 0L,
    val boostTitaniumVest: Long = 0L,
    val boostRadarPulse: Long = 0L,
    val boostRapidReload: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DiamondLedgerEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val source: String = "MATCH_REWARD",
    val amount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val placement: Long = 16L,
    val totalPlayers: Long = 12L,
    val eliminations: Long = 0L,
    val cratesLooted: Long = 0L,
    val diamondsEarned: Long = 0L,
    val survivalSeconds: Long = 0L,
    val skinUsed: String = "skin_recruit",
    val victory: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)
