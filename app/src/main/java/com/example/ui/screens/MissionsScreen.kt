package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AchievementDef
import com.example.data.DiamondLedgerEntry
import com.example.data.GameCatalog
import com.example.data.PlayerRepository
import com.example.data.UserProfile
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.LootEmerald
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold
import com.example.ui.theme.ZoneCrimson
import com.example.viewmodel.UiState

@Composable
fun MissionsScreen(
    profile: UserProfile,
    ledgerState: UiState<List<DiamondLedgerEntry>>,
    busyActionId: String?,
    onClaimDailyLogin: () -> Unit,
    onClaimAchievement: (AchievementDef) -> Unit
) {
    val today = PlayerRepository.currentUtcDate()
    val yesterday = PlayerRepository.previousUtcDate()
    val claimedToday = profile.lastLoginDate == today
    val streak = profile.loginStreak.toInt()
    val nextDayNumber = when {
        claimedToday -> streak.coerceIn(1, 7)
        profile.lastLoginDate == yesterday -> if (streak >= 7) 1 else streak + 1
        else -> 1
    }
    val nextReward = GameCatalog.dailyStreakRewards[(nextDayNumber - 1).coerceIn(0, 6)]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Daily Login Streak Card
        item {
            Surface(
                color = SurfaceDark,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.5.dp, DiamondCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = null,
                                tint = DiamondCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "7-DAY FREE LOGIN SUPPLY",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Current Streak: $streak / 7 Days",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                        Surface(
                            color = LootEmerald.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "NO MONEY",
                                style = MaterialTheme.typography.labelSmall,
                                color = LootEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(GameCatalog.dailyStreakRewards) { idx, reward ->
                            val dayNum = idx + 1
                            val isClaimed = when {
                                claimedToday -> dayNum <= streak
                                profile.lastLoginDate == yesterday -> dayNum <= streak
                                else -> false
                            }
                            val isNext = !claimedToday && dayNum == nextDayNumber
                            val borderColor = when {
                                isNext -> DiamondCyan
                                isClaimed -> LootEmerald.copy(alpha = 0.5f)
                                else -> OutlineSubtle
                            }
                            Surface(
                                color = if (isNext) DiamondCyan.copy(alpha = 0.14f) else SurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, borderColor),
                                modifier = Modifier.width(74.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "DAY $dayNum",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isNext) DiamondCyan else TextSecondary
                                    )
                                    Icon(
                                        imageVector = if (isClaimed) Icons.Filled.CheckCircle else Icons.Filled.Diamond,
                                        contentDescription = null,
                                        tint = when {
                                            isClaimed -> LootEmerald
                                            dayNum == 7 -> VictoryGold
                                            else -> DiamondCyan
                                        },
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "+$reward",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onClaimDailyLogin,
                        enabled = !claimedToday && busyActionId == null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DiamondCyan,
                            contentColor = BgObsidian,
                            disabledContainerColor = SurfaceElevated,
                            disabledContentColor = TextSecondary
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("claim_daily_login_button")
                    ) {
                        if (busyActionId == "daily_login") {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = if (claimedToday) Icons.Filled.CheckCircle else Icons.Filled.Diamond,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (claimedToday) {
                                    "DAY $streak CLAIMED • COME BACK TOMORROW"
                                } else {
                                    "CLAIM DAY $nextDayNumber (+$nextReward FREE 💎)"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Achievements Header
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = VictoryGold,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "COMBAT ACHIEVEMENTS",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
        }

        items(GameCatalog.achievements, key = { it.id }) { achievement ->
            val progress = achievement.progressSelector(profile).coerceAtMost(achievement.target)
            val isClaimed = profile.claimedAchievements.contains(achievement.id)
            val canClaim = !isClaimed && progress >= achievement.target

            Surface(
                color = SurfaceDark,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    1.dp,
                    if (canClaim) VictoryGold.copy(alpha = 0.7f) else OutlineSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = achievement.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = achievement.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            color = DiamondCyan.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "+${achievement.rewardDiamonds} 💎",
                                style = MaterialTheme.typography.labelLarge,
                                color = DiamondCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            LinearProgressIndicator(
                                progress = { progress.toFloat() / achievement.target.toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (isClaimed) LootEmerald else VictoryGold,
                                trackColor = SurfaceElevated
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$progress / ${achievement.target}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }

                        Button(
                            onClick = { onClaimAchievement(achievement) },
                            enabled = canClaim && busyActionId == null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VictoryGold,
                                contentColor = BgObsidian,
                                disabledContainerColor = SurfaceElevated,
                                disabledContentColor = if (isClaimed) LootEmerald else TextSecondary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("claim_achievement_${achievement.id}")
                        ) {
                            Text(
                                text = when {
                                    isClaimed -> "CLAIMED"
                                    canClaim -> "CLAIM"
                                    else -> "LOCKED"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Diamond Ledger Header
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = DiamondCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "FREE DIAMOND LEDGER",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
        }

        when (ledgerState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = DiamondCyan)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(
                        text = ledgerState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZoneCrimson
                    )
                }
            }
            is UiState.Success -> {
                val entries = ledgerState.data
                if (entries.isEmpty()) {
                    item {
                        Text(
                            text = "Play matches or claim daily supplies to build your diamond ledger.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                } else {
                    items(entries, key = { it.id }) { entry ->
                        val positive = entry.amount >= 0
                        Surface(
                            color = SurfaceDark,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, OutlineSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = entry.source.replace("_", " "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = if (positive) "+${entry.amount} 💎" else "${entry.amount} 💎",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (positive) LootEmerald else BlazeOrange
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
