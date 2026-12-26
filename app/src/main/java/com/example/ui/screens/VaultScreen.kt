package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.data.MatchRecord
import com.example.data.UserProfile
import com.example.ui.components.AvatarEmblem
import com.example.ui.components.SkinPreviewArt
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
fun VaultScreen(
    profile: UserProfile,
    matchHistoryState: UiState<List<MatchRecord>>,
    onEquipSkin: (String) -> Unit,
    onEquipAvatar: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val ownedSkins = GameCatalog.skins.filter { profile.ownedSkins.contains(it.id) }
    val ownedAvatars = GameCatalog.avatars.filter { profile.ownedAvatars.contains(it.id) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Owned Skins Carousel
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Checkroom,
                    contentDescription = null,
                    tint = BlazeOrange,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "MY COSMETIC SKINS (${ownedSkins.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(ownedSkins, key = { it.id }) { skin ->
                    val equipped = skin.id == profile.equippedSkinId
                    Surface(
                        onClick = { if (!equipped) onEquipSkin(skin.id) },
                        color = SurfaceDark,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.5.dp, if (equipped) LootEmerald else OutlineSubtle),
                        modifier = Modifier.width(148.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SkinPreviewArt(
                                skin = skin,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                            )
                            Text(
                                text = skin.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = if (equipped) "EQUIPPED" else "TAP TO EQUIP",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (equipped) LootEmerald else DiamondCyan
                            )
                        }
                    }
                }
            }
        }

        // Owned Avatars Carousel
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Face,
                    contentDescription = null,
                    tint = DiamondCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "MY EXCLUSIVE AVATARS (${ownedAvatars.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(ownedAvatars, key = { it.id }) { avatar ->
                    val equipped = avatar.id == profile.equippedAvatarId
                    Surface(
                        onClick = { if (!equipped) onEquipAvatar(avatar.id) },
                        color = SurfaceDark,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.5.dp, if (equipped) DiamondCyan else OutlineSubtle),
                        modifier = Modifier.width(134.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AvatarEmblem(avatar = avatar, size = 60.dp)
                            Text(
                                text = avatar.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = if (equipped) "EQUIPPED" else "TAP TO EQUIP",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (equipped) LootEmerald else DiamondCyan
                            )
                        }
                    }
                }
            }
        }

        // Match History
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.MilitaryTech,
                    contentDescription = null,
                    tint = VictoryGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "RECENT MATCHES",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
        }

        when (matchHistoryState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BlazeOrange)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(
                        text = matchHistoryState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZoneCrimson
                    )
                }
            }
            is UiState.Success -> {
                val records = matchHistoryState.data
                if (records.isEmpty()) {
                    item {
                        Surface(
                            color = SurfaceDark,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, OutlineSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No matches recorded yet. Drop into an island match from the Lobby to earn free diamonds!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(records, key = { it.id }) { match ->
                        Surface(
                            color = SurfaceDark,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (match.victory) VictoryGold.copy(alpha = 0.65f) else OutlineSubtle
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = if (match.victory) "BLAZE VICTORY #1" else "RANK #${match.placement} / ${match.totalPlayers}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (match.victory) VictoryGold else TextPrimary
                                    )
                                    Text(
                                        text = "${match.eliminations} Elims • ${match.cratesLooted} Crates • ${match.survivalSeconds}s",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                                Surface(
                                    color = SurfaceElevated,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "+${match.diamondsEarned} 💎",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DiamondCyan,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sign-Out Footer
        item {
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, OutlineSubtle),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.sign_out).uppercase(),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
