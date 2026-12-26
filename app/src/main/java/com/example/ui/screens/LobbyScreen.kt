package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.data.PlayerRepository
import com.example.data.UserProfile
import com.example.ui.components.AvatarEmblem
import com.example.ui.components.SkinPreviewArt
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

@Composable
fun LobbyScreen(
    profile: UserProfile,
    onDropIntoMatch: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenShop: () -> Unit,
    onUpdateCallsign: (String) -> Unit
) {
    val skin = remember(profile.equippedSkinId) { GameCatalog.skinById(profile.equippedSkinId) }
    val avatar = remember(profile.equippedAvatarId) { GameCatalog.avatarById(profile.equippedAvatarId) }
    val canClaimDaily = remember(profile.lastLoginDate) {
        profile.lastLoginDate != PlayerRepository.currentUtcDate()
    }

    var showCallsignDialog by remember { mutableStateOf(false) }
    var draftName by remember(profile.displayName) { mutableStateOf(profile.displayName) }

    val rankTitle = when {
        profile.matchesWon >= 10 -> "APEX GRANDMASTER"
        profile.matchesWon >= 5 -> "HEROIC STRIKER"
        profile.matchesWon >= 2 -> "DIAMOND ELITE"
        profile.matchesPlayed >= 1 -> "ZONE VETERAN"
        else -> "TACTICAL RECRUIT"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Drop Banner + Player Card
        item {
            Surface(
                color = SurfaceDark,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_lobby_hero),
                        contentDescription = "BlazeDrop Island Dropzone",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        BgObsidian.copy(alpha = 0.25f),
                                        BgObsidian.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AvatarEmblem(avatar = avatar, size = 54.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = profile.displayName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = TextPrimary
                                        )
                                        IconButton(
                                            onClick = {
                                                draftName = profile.displayName
                                                showCallsignDialog = true
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = "Edit callsign",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = rankTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VictoryGold
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SkinPreviewArt(
                                skin = skin,
                                modifier = Modifier.size(width = 92.dp, height = 76.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "EQUIPPED LOADOUT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DiamondCyan
                                )
                                Text(
                                    text = skin.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = skin.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Login Banner if unclaimed
        if (canClaimDaily) {
            item {
                Surface(
                    onClick = onOpenMissions,
                    color = DiamondCyan.copy(alpha = 0.12f),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.5.dp, DiamondCyan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lobby_daily_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CardGiftcard,
                                contentDescription = null,
                                tint = DiamondCyan,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "FREE DAILY SUPPLY READY",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DiamondCyan
                                )
                                Text(
                                    text = "Claim today's free diamonds & extend your streak!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                        Text(
                            text = "CLAIM →",
                            style = MaterialTheme.typography.labelLarge,
                            color = DiamondCyan
                        )
                    }
                }
            }
        }

        // Primary Drop-In Action Card
        item {
            Surface(
                color = SurfaceDark,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, BlazeOrange.copy(alpha = 0.55f)),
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
                        Column {
                            Text(
                                text = "SOLO BATTLE ROYALE",
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "12 Survivors • Shrinking Storm • Diamond Drops",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            color = BlazeOrange.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "+50 💎 WIN",
                                style = MaterialTheme.typography.labelMedium,
                                color = VictoryGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PayoutBadge("1st Place", "+50 💎", VictoryGold, Modifier.weight(1f))
                        PayoutBadge("Per Elim", "+4 💎", BlazeOrange, Modifier.weight(1f))
                        PayoutBadge("Crate", "+10 💎", DiamondCyan, Modifier.weight(1f))
                    }

                    Button(
                        onClick = onDropIntoMatch,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BlazeOrange,
                            contentColor = BgObsidian
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("deploy_match_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.deploy_match),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }
        }

        // Active Temporary Boosters Summary
        item {
            val activeCount = listOf(
                profile.boostDoubleDiamonds,
                profile.boostTitaniumVest,
                profile.boostRadarPulse,
                profile.boostRapidReload
            ).count { it > 0L }

            Surface(
                color = SurfaceDark,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = VictoryGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ACTIVE MATCH BOOSTERS ($activeCount)",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                        TextButton(onClick = onOpenShop) {
                            Text("GET MORE", color = DiamondCyan)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BoosterMiniPill("2x 💎", profile.boostDoubleDiamonds, DiamondCyan, Modifier.weight(1f))
                        BoosterMiniPill("Shield", profile.boostTitaniumVest, LootEmerald, Modifier.weight(1f))
                        BoosterMiniPill("Radar", profile.boostRadarPulse, VictoryGold, Modifier.weight(1f))
                        BoosterMiniPill("Rapid", profile.boostRapidReload, BlazeOrange, Modifier.weight(1f))
                    }
                }
            }
        }

        // Career Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    icon = Icons.Filled.MilitaryTech,
                    label = "Wins",
                    value = "${profile.matchesWon}",
                    accent = VictoryGold,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Filled.GpsFixed,
                    label = "Elims",
                    value = "${profile.totalEliminations}",
                    accent = BlazeOrange,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Filled.Diamond,
                    label = "Earned",
                    value = "${profile.lifetimeDiamondsEarned}",
                    accent = DiamondCyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showCallsignDialog) {
        AlertDialog(
            onDismissRequest = { showCallsignDialog = false },
            containerColor = SurfaceDark,
            title = {
                Text("Update Callsign", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 24) draftName = it },
                    label = { Text("Striker Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftName.isNotBlank()) {
                            onUpdateCallsign(draftName)
                            showCallsignDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BlazeOrange)
                ) {
                    Text("Save", color = BgObsidian)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCallsignDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun PayoutBadge(title: String, amount: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = SurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(text = amount, style = MaterialTheme.typography.labelLarge, color = color)
        }
    }
}

@Composable
private fun BoosterMiniPill(label: String, charges: Long, color: Color, modifier: Modifier = Modifier) {
    val active = charges > 0L
    Surface(
        color = if (active) color.copy(alpha = 0.16f) else SurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (active) color.copy(alpha = 0.5f) else OutlineSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) color else TextSecondary
            )
            Text(
                text = if (active) "${charges}x" else "0",
                style = MaterialTheme.typography.labelMedium,
                color = if (active) TextPrimary else TextSecondary
            )
        }
    }
}

@Composable
private fun StatTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceDark,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Text(text = value, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}
