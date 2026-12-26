package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.CosmeticSkin
import com.example.data.ExclusiveAvatar
import com.example.data.ItemRarity
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.DiamondCyanDim
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextPrimary

@Composable
fun DiamondBalanceChip(
    diamonds: Long,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DiamondCyanDim.copy(alpha = 0.85f),
        shape = RoundedCornerShape(50.dp),
        border = BorderStroke(1.5.dp, DiamondCyan.copy(alpha = 0.65f)),
        modifier = modifier.testTag("diamond_balance_chip")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Diamond,
                contentDescription = "Free diamonds balance",
                tint = DiamondCyan,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = diamonds.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "FREE",
                style = MaterialTheme.typography.labelSmall,
                color = DiamondCyan
            )
        }
    }
}

@Composable
fun RarityBadge(rarity: ItemRarity) {
    val color = Color(rarity.colorHex)
    Surface(
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = rarity.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun AvatarEmblem(
    avatar: ExclusiveAvatar,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(avatar.primaryColor.copy(alpha = 0.45f), BgObsidian)
                )
            )
            .border(2.dp, avatar.accentColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (avatar.portraitDrawable != null) {
            Image(
                painter = painterResource(id = avatar.portraitDrawable),
                contentDescription = avatar.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            val icon = when (avatar.id) {
                "avatar_wolf" -> Icons.Filled.Pets
                "avatar_phoenix" -> Icons.Filled.LocalFireDepartment
                "avatar_crown" -> Icons.Filled.WorkspacePremium
                else -> Icons.Filled.Shield
            }
            Icon(
                imageVector = icon,
                contentDescription = avatar.name,
                tint = avatar.primaryColor,
                modifier = Modifier.size(size * 0.54f)
            )
        }
    }
}

@Composable
fun SkinPreviewArt(
    skin: CosmeticSkin,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        SurfaceDark,
                        skin.primaryColor.copy(alpha = 0.35f),
                        BgObsidian
                    )
                )
            )
            .border(1.dp, skin.accentColor.copy(alpha = 0.45f), MaterialTheme.shapes.small),
        contentAlignment = Alignment.Center
    ) {
        if (skin.showcaseDrawable != null) {
            Image(
                painter = painterResource(id = skin.showcaseDrawable),
                contentDescription = skin.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                // Tactical exo-armor emblem
                drawCircle(
                    color = skin.primaryColor.copy(alpha = 0.28f),
                    radius = size.minDimension * 0.44f,
                    center = Offset(cx, cy)
                )
                val shieldPath = Path().apply {
                    moveTo(cx, cy - size.minDimension * 0.34f)
                    lineTo(cx + size.minDimension * 0.28f, cy - size.minDimension * 0.14f)
                    lineTo(cx + size.minDimension * 0.20f, cy + size.minDimension * 0.24f)
                    lineTo(cx, cy + size.minDimension * 0.38f)
                    lineTo(cx - size.minDimension * 0.20f, cy + size.minDimension * 0.24f)
                    lineTo(cx - size.minDimension * 0.28f, cy - size.minDimension * 0.14f)
                    close()
                }
                drawPath(path = shieldPath, color = skin.primaryColor)
                drawPath(path = shieldPath, color = skin.accentColor, style = Stroke(width = 4f))
                drawCircle(color = skin.accentColor, radius = 9f, center = Offset(cx, cy - 4f))
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = skin.accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
