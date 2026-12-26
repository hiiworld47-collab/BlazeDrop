package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CosmeticSkin
import com.example.data.ExclusiveAvatar
import com.example.data.GameCatalog
import com.example.data.ShopCategory
import com.example.data.TemporaryBooster
import com.example.data.UserProfile
import com.example.ui.components.AvatarEmblem
import com.example.ui.components.RarityBadge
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
fun ShopScreen(
    profile: UserProfile,
    selectedCategory: ShopCategory,
    busyActionId: String?,
    onSelectCategory: (ShopCategory) -> Unit,
    onPurchaseSkin: (CosmeticSkin) -> Unit,
    onEquipSkin: (String) -> Unit,
    onPurchaseBooster: (TemporaryBooster) -> Unit,
    onPurchaseAvatar: (ExclusiveAvatar) -> Unit,
    onEquipAvatar: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Reward Shop Header Banner
        item {
            Surface(
                color = SurfaceDark,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, DiamondCyan.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FREE DIAMOND REWARD SHOP",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Spend diamonds earned from matches, streaks & achievements.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        color = DiamondCyan.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DiamondCyan.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Diamond,
                                contentDescription = null,
                                tint = DiamondCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${profile.diamonds}",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ShopCategory.entries) { category ->
                    val selected = category == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(category) },
                        label = {
                            Text(
                                text = category.label.uppercase(),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BlazeOrange,
                            selectedLabelColor = BgObsidian,
                            containerColor = SurfaceDark,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = OutlineSubtle,
                            selectedBorderColor = BlazeOrange
                        ),
                        modifier = Modifier.testTag("shop_filter_${category.name.lowercase()}")
                    )
                }
            }
        }

        // Cosmetic Skins
        if (selectedCategory == ShopCategory.ALL || selectedCategory == ShopCategory.SKIN) {
            item {
                SectionHeader(
                    icon = Icons.Filled.Checkroom,
                    title = "COSMETIC SKINS",
                    tint = BlazeOrange
                )
            }
            items(GameCatalog.skins.filter { it.priceDiamonds > 0 }, key = { it.id }) { skin ->
                val isOwned = profile.ownedSkins.contains(skin.id)
                val isEquipped = profile.equippedSkinId == skin.id
                val canAfford = profile.diamonds >= skin.priceDiamonds

                Surface(
                    color = SurfaceDark,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, if (isEquipped) LootEmerald else OutlineSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SkinPreviewArt(
                            skin = skin,
                            modifier = Modifier.size(width = 96.dp, height = 88.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RarityBadge(skin.rarity)
                            Text(
                                text = skin.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = skin.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Button(
                                onClick = {
                                    when {
                                        isEquipped -> Unit
                                        isOwned -> onEquipSkin(skin.id)
                                        else -> onPurchaseSkin(skin)
                                    }
                                },
                                enabled = busyActionId == null && !isEquipped && (isOwned || canAfford),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        isOwned -> LootEmerald
                                        else -> DiamondCyan
                                    },
                                    contentColor = BgObsidian,
                                    disabledContainerColor = SurfaceElevated,
                                    disabledContentColor = if (isEquipped) LootEmerald else TextSecondary
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("shop_buy_${skin.id}")
                            ) {
                                Text(
                                    text = when {
                                        isEquipped -> "EQUIPPED"
                                        isOwned -> "EQUIP SKIN"
                                        canAfford -> "UNLOCK • ${skin.priceDiamonds} 💎"
                                        else -> "NEED ${skin.priceDiamonds} 💎"
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }

        // Temporary Boosters
        if (selectedCategory == ShopCategory.ALL || selectedCategory == ShopCategory.BOOSTER) {
            item {
                SectionHeader(
                    icon = Icons.Filled.Bolt,
                    title = "TEMPORARY BOOSTERS",
                    tint = VictoryGold
                )
            }
            items(GameCatalog.boosters, key = { it.id }) { booster ->
                val charges = when (booster.id) {
                    "boost_double_diamonds" -> profile.boostDoubleDiamonds
                    "boost_titanium_vest" -> profile.boostTitaniumVest
                    "boost_radar_pulse" -> profile.boostRadarPulse
                    "boost_rapid_reload" -> profile.boostRapidReload
                    else -> 0L
                }
                val canAfford = profile.diamonds >= booster.priceDiamonds

                Surface(
                    color = SurfaceDark,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, if (charges > 0L) booster.accentColor.copy(alpha = 0.6f) else OutlineSubtle),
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = booster.accentColor.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = booster.accentColor,
                                        modifier = Modifier.padding(10.dp).size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RarityBadge(booster.rarity)
                                        if (charges > 0L) {
                                            Text(
                                                text = "ACTIVE: ${charges}x",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = LootEmerald
                                            )
                                        }
                                    }
                                    Text(
                                        text = booster.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        Text(
                            text = booster.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Button(
                            onClick = { onPurchaseBooster(booster) },
                            enabled = busyActionId == null && canAfford && charges + booster.chargesGranted <= 99L,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VictoryGold,
                                contentColor = BgObsidian,
                                disabledContainerColor = SurfaceElevated,
                                disabledContentColor = TextSecondary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("shop_buy_${booster.id}")
                        ) {
                            Text(
                                text = if (canAfford) {
                                    "ACTIVATE +${booster.chargesGranted} MATCHES • ${booster.priceDiamonds} 💎"
                                } else {
                                    "NEED ${booster.priceDiamonds} 💎"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Exclusive Avatars
        if (selectedCategory == ShopCategory.ALL || selectedCategory == ShopCategory.AVATAR) {
            item {
                SectionHeader(
                    icon = Icons.Filled.Face,
                    title = "EXCLUSIVE AVATARS",
                    tint = DiamondCyan
                )
            }
            items(GameCatalog.avatars.filter { it.priceDiamonds > 0 }, key = { it.id }) { avatar ->
                val isOwned = profile.ownedAvatars.contains(avatar.id)
                val isEquipped = profile.equippedAvatarId == avatar.id
                val canAfford = profile.diamonds >= avatar.priceDiamonds

                Surface(
                    color = SurfaceDark,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, if (isEquipped) DiamondCyan else OutlineSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AvatarEmblem(avatar = avatar, size = 68.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RarityBadge(avatar.rarity)
                            Text(
                                text = avatar.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = avatar.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Button(
                                onClick = {
                                    when {
                                        isEquipped -> Unit
                                        isOwned -> onEquipAvatar(avatar.id)
                                        else -> onPurchaseAvatar(avatar)
                                    }
                                },
                                enabled = busyActionId == null && !isEquipped && (isOwned || canAfford),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isOwned) LootEmerald else DiamondCyan,
                                    contentColor = BgObsidian,
                                    disabledContainerColor = SurfaceElevated,
                                    disabledContentColor = if (isEquipped) DiamondCyan else TextSecondary
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("shop_buy_${avatar.id}")
                            ) {
                                if (isEquipped) {
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = when {
                                        isEquipped -> "EQUIPPED"
                                        isOwned -> "EQUIP AVATAR"
                                        canAfford -> "UNLOCK • ${avatar.priceDiamonds} 💎"
                                        else -> "NEED ${avatar.priceDiamonds} 💎"
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    tint: androidx.compose.ui.graphics.Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
    }
}
