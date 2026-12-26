package com.example.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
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
import com.example.viewmodel.MatchOutcomeSummary
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ArenaScreen(
    profile: UserProfile,
    outcomeSummary: MatchOutcomeSummary?,
    onMatchCompleted: (placement: Int, totalPlayers: Int, eliminations: Int, cratesLooted: Int, survivalSeconds: Int) -> Unit,
    onExitToLobby: () -> Unit
) {
    var matchState by remember { mutableStateOf(MatchEngine.createInitialMatch(profile)) }
    var outcomeReported by remember { mutableStateOf(false) }
    var showRetreatDialog by remember { mutableStateOf(false) }

    var joyX by remember { mutableStateOf(0f) }
    var joyY by remember { mutableStateOf(0f) }
    var isFiring by remember { mutableStateOf(false) }
    var pendingDash by remember { mutableStateOf(false) }
    var pendingHeal by remember { mutableStateOf(false) }

    val mapBitmap = androidx.compose.ui.graphics.ImageBitmap.imageResource(id = R.drawable.img_arena_bg)

    BackHandler(enabled = outcomeSummary == null) {
        showRetreatDialog = true
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.005f, 0.05f)
                lastNanos = frameNanos

                if (!showRetreatDialog && !matchState.isFinished) {
                    matchState = MatchEngine.step(
                        state = matchState,
                        dt = dt,
                        moveX = joyX,
                        moveY = joyY,
                        firing = isFiring,
                        dashTriggered = pendingDash,
                        healTriggered = pendingHeal
                    )
                    pendingDash = false
                    pendingHeal = false
                }
            }
        }
    }

    LaunchedEffect(matchState.isFinished) {
        if (matchState.isFinished && !outcomeReported) {
            outcomeReported = true
            onMatchCompleted(
                matchState.placement,
                matchState.totalPlayers,
                matchState.eliminations,
                matchState.cratesLooted,
                matchState.elapsedSeconds.roundToInt()
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
    ) {
        // Real-time 2D Battleground Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val camX = (matchState.playerX - size.width / 2f)
                .coerceIn(0f, (matchState.worldWidth - size.width).coerceAtLeast(0f))
            val camY = (matchState.playerY - size.height / 2f)
                .coerceIn(0f, (matchState.worldHeight - size.height).coerceAtLeast(0f))

            // Draw terrain background
            drawImage(
                image = mapBitmap,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(mapBitmap.width, mapBitmap.height),
                dstOffset = IntOffset((-camX).roundToInt(), (-camY).roundToInt()),
                dstSize = IntSize(matchState.worldWidth.roundToInt(), matchState.worldHeight.roundToInt())
            )

            // Storm overlay outside safe zone
            val zScreenX = matchState.zoneCenterX - camX
            val zScreenY = matchState.zoneCenterY - camY
            drawStormRing(zScreenX, zScreenY, matchState.zoneRadius)

            // Draw loot & diamond crates
            for (item in matchState.loot) {
                val sx = item.x - camX
                val sy = item.y - camY
                if (sx < -40f || sx > size.width + 40f || sy < -40f || sy > size.height + 40f) continue
                drawLootMarker(sx, sy, item.type)
            }

            // Draw projectiles
            for (proj in matchState.projectiles) {
                val sx = proj.x - camX
                val sy = proj.y - camY
                drawCircle(color = proj.color, radius = 5f, center = Offset(sx, sy))
                drawCircle(color = Color.White, radius = 2.2f, center = Offset(sx, sy))
            }

            // Draw AI bots
            for (bot in matchState.bots) {
                val sx = bot.x - camX
                val sy = bot.y - camY
                if (sx < -50f || sx > size.width + 50f || sy < -50f || sy > size.height + 50f) continue
                drawFighter(
                    cx = sx,
                    cy = sy,
                    angleRad = bot.aimAngle,
                    bodyColor = bot.color,
                    accentColor = Color.White,
                    hpRatio = (bot.hp / bot.maxHp).coerceIn(0f, 1f),
                    shieldRatio = (bot.shield / 50f).coerceIn(0f, 1f),
                    isPlayer = false
                )
            }

            // Draw player
            val pScreenX = matchState.playerX - camX
            val pScreenY = matchState.playerY - camY
            drawFighter(
                cx = pScreenX,
                cy = pScreenY,
                angleRad = matchState.playerAimAngle,
                bodyColor = matchState.skinPrimaryColor,
                accentColor = matchState.skinAccentColor,
                hpRatio = (matchState.playerHp / matchState.playerMaxHp).coerceIn(0f, 1f),
                shieldRatio = (matchState.playerShield / matchState.playerMaxShield).coerceIn(0f, 1f),
                isPlayer = true,
                isDashing = matchState.playerDashTimer > 0f
            )

            // Draw floating callouts
            val textPaint = android.graphics.Paint().apply {
                textAlign = android.graphics.Paint.Align.CENTER
                textSize = 32f
                isFakeBoldText = true
                isAntiAlias = true
            }
            for (callout in matchState.callouts) {
                val sx = callout.x - camX
                val sy = callout.y - camY
                textPaint.color = android.graphics.Color.argb(
                    (callout.ttl.coerceIn(0f, 1f) * 255).toInt(),
                    (callout.color.red * 255).toInt(),
                    (callout.color.green * 255).toInt(),
                    (callout.color.blue * 255).toInt()
                )
                drawContext.canvas.nativeCanvas.drawText(callout.text, sx, sy, textPaint)
            }

            // Red warning border if outside storm zone
            if (matchState.isOutsideZone) {
                drawRect(
                    color = ZoneCrimson.copy(alpha = 0.22f),
                    style = Stroke(width = 24f)
                )
            }
        }

        // Top HUD Overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Tactical Radar Minimap
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(BgObsidian.copy(alpha = 0.82f))
                        .border(1.5.dp, OutlineSubtle, RoundedCornerShape(14.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                        val scaleX = size.width / matchState.worldWidth
                        val scaleY = size.height / matchState.worldHeight

                        // Safe zone on radar
                        drawCircle(
                            color = DiamondCyan.copy(alpha = 0.7f),
                            radius = matchState.zoneRadius * scaleX,
                            center = Offset(matchState.zoneCenterX * scaleX, matchState.zoneCenterY * scaleY),
                            style = Stroke(width = 2f)
                        )
                        // Diamond crates
                        for (item in matchState.loot) {
                            if (item.type == LootType.DIAMOND_CRATE) {
                                drawCircle(
                                    color = DiamondCyan,
                                    radius = 4f,
                                    center = Offset(item.x * scaleX, item.y * scaleY)
                                )
                            }
                        }
                        // Bots
                        for (bot in matchState.bots) {
                            drawCircle(
                                color = ZoneCrimson,
                                radius = 3f,
                                center = Offset(bot.x * scaleX, bot.y * scaleY)
                            )
                        }
                        // Player dot
                        drawCircle(
                            color = VictoryGold,
                            radius = 5f,
                            center = Offset(matchState.playerX * scaleX, matchState.playerY * scaleY)
                        )
                    }
                }

                // Alive, Kills, Earned Diamonds + Exit
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HudChip(label = "ALIVE", value = "${matchState.aliveCount}/${matchState.totalPlayers}", accent = BlazeOrange)
                        HudChip(label = "ELIMS", value = "${matchState.eliminations}", accent = VictoryGold)
                        HudChip(
                            label = if (matchState.doubleDiamondsActive) "2X 💎" else "💎",
                            value = "+${matchState.liveDiamondsEarned}",
                            accent = DiamondCyan
                        )
                        IconButton(
                            onClick = { showRetreatDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SurfaceDark.copy(alpha = 0.85f))
                                .border(1.dp, OutlineSubtle, CircleShape)
                                .testTag("retreat_match_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "Leave match",
                                tint = TextPrimary
                            )
                        }
                    }

                    // Combat feed pill
                    Surface(
                        color = SurfaceDark.copy(alpha = 0.82f),
                        shape = RoundedCornerShape(50.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle)
                    ) {
                        Text(
                            text = if (matchState.isOutsideZone) "⚠ OUTSIDE SAFE ZONE — MOVE INSIDE!" else matchState.feedMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (matchState.isOutsideZone) ZoneCrimson else TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Bottom Controls & Vitals HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Controls row: Left Joystick + Right Action Cluster
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Virtual Movement Joystick
                VirtualJoystick(
                    onMove = { x, y ->
                        joyX = x
                        joyY = y
                    }
                )

                // Right Tactical Action Buttons
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Medkit button
                        Surface(
                            onClick = { if (matchState.medkits > 0) pendingHeal = true },
                            enabled = matchState.medkits > 0,
                            color = SurfaceDark.copy(alpha = 0.9f),
                            shape = CircleShape,
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (matchState.medkits > 0) LootEmerald else OutlineSubtle
                            ),
                            modifier = Modifier
                                .size(60.dp)
                                .testTag("medkit_button")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalHospital,
                                    contentDescription = "Use Medkit",
                                    tint = if (matchState.medkits > 0) LootEmerald else TextSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "x${matchState.medkits}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary
                                )
                            }
                        }

                        // Dash button
                        val dashReady = matchState.playerDashCooldown <= 0f
                        Surface(
                            onClick = { if (dashReady) pendingDash = true },
                            enabled = dashReady,
                            color = SurfaceDark.copy(alpha = 0.9f),
                            shape = CircleShape,
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (dashReady) DiamondCyan else OutlineSubtle
                            ),
                            modifier = Modifier
                                .size(60.dp)
                                .testTag("dash_button")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = "Tactical Dash",
                                    tint = if (dashReady) DiamondCyan else TextSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = if (dashReady) "DASH" else "${matchState.playerDashCooldown.roundToInt()}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    // Hold-to-Fire Trigger
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .background(
                                if (isFiring) VictoryGold else BlazeOrange
                            )
                            .border(3.dp, TextPrimary.copy(alpha = 0.85f), CircleShape)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        isFiring = true
                                        tryAwaitRelease()
                                        isFiring = false
                                    }
                                )
                            }
                            .testTag("fire_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.GpsFixed,
                                contentDescription = "Fire Weapon",
                                tint = BgObsidian,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "FIRE",
                                style = MaterialTheme.typography.labelLarge,
                                color = BgObsidian
                            )
                        }
                    }
                }
            }

            // Bottom Health / Shield / Weapon Bar
            Surface(
                color = SurfaceDark.copy(alpha = 0.92f),
                shape = MaterialTheme.shapes.medium,
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "HP ${matchState.playerHp.roundToInt()}/${matchState.playerMaxHp.roundToInt()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = LootEmerald
                        )
                        Text(
                            text = matchState.playerWeapon.displayName.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = matchState.playerWeapon.color
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = DiamondCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${matchState.playerShield.roundToInt()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = DiamondCyan
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { (matchState.playerHp / matchState.playerMaxHp).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (matchState.playerHp < 30f) ZoneCrimson else LootEmerald,
                        trackColor = SurfaceElevated
                    )
                    if (matchState.playerShield > 0f) {
                        LinearProgressIndicator(
                            progress = { (matchState.playerShield / matchState.playerMaxShield).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = DiamondCyan,
                            trackColor = SurfaceElevated
                        )
                    }
                }
            }
        }

        // Retreat Confirmation Dialog
        if (showRetreatDialog && outcomeSummary == null) {
            AlertDialog(
                onDismissRequest = { showRetreatDialog = false },
                containerColor = SurfaceDark,
                title = {
                    Text("Retreat From Match?", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                },
                text = {
                    Text(
                        "Leaving early forfeits placement rewards for this drop. Finish the match to earn full free diamonds!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showRetreatDialog = false
                            onExitToLobby()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ZoneCrimson)
                    ) {
                        Text("Retreat", color = TextPrimary)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRetreatDialog = false }) {
                        Text("Keep Fighting", color = DiamondCyan)
                    }
                }
            )
        }

        // Match Result Modal
        if (outcomeSummary != null) {
            MatchResultOverlay(
                summary = outcomeSummary,
                onContinue = onExitToLobby
            )
        }
    }
}

@Composable
private fun HudChip(label: String, value: String, accent: Color) {
    Surface(
        color = SurfaceDark.copy(alpha = 0.88f),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(text = value, style = MaterialTheme.typography.labelLarge, color = accent)
        }
    }
}

@Composable
private fun VirtualJoystick(
    onMove: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadius = 46f

    Box(
        modifier = Modifier
            .size(124.dp)
            .clip(CircleShape)
            .background(SurfaceDark.copy(alpha = 0.6f))
            .border(2.dp, OutlineSubtle.copy(alpha = 0.85f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val raw = knobOffset + dragAmount
                        val dist = hypot(raw.x, raw.y)
                        knobOffset = if (dist > maxRadius) {
                            Offset(raw.x / dist * maxRadius, raw.y / dist * maxRadius)
                        } else {
                            raw
                        }
                        onMove(knobOffset.x / maxRadius, knobOffset.y / maxRadius)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = DiamondCyan.copy(alpha = 0.25f),
                radius = 44.dp.toPx(),
                center = center,
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = BlazeOrange,
                radius = 22.dp.toPx(),
                center = center + knobOffset
            )
            drawCircle(
                color = TextPrimary.copy(alpha = 0.8f),
                radius = 10.dp.toPx(),
                center = center + knobOffset
            )
        }
    }
}

@Composable
private fun MatchResultOverlay(
    summary: MatchOutcomeSummary,
    onContinue: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian.copy(alpha = 0.86f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = SurfaceDark,
            shape = MaterialTheme.shapes.large,
            border = androidx.compose.foundation.BorderStroke(
                2.dp,
                if (summary.isVictory) VictoryGold else BlazeOrange
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MilitaryTech,
                    contentDescription = null,
                    tint = if (summary.isVictory) VictoryGold else BlazeOrange,
                    modifier = Modifier.size(56.dp)
                )
                Text(
                    text = if (summary.isVictory) "BLAZE VICTORY! #1" else "RANK #${summary.placement} / ${summary.totalPlayers}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (summary.isVictory) VictoryGold else TextPrimary
                )
                Text(
                    text = if (summary.isVictory) {
                        "Last striker standing on the island!"
                    } else {
                        "Strong run! Every match earns free diamonds."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Surface(
                    color = SurfaceElevated,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RewardRow("Placement Bonus (#${summary.placement})", "+${summary.placementDiamonds} 💎")
                        RewardRow("Eliminations (${summary.eliminations}x)", "+${summary.eliminationDiamonds} 💎")
                        RewardRow("Diamond Crates (${summary.cratesLooted}x)", "+${summary.crateDiamonds} 💎")
                        if (summary.boosterMultiplier > 1) {
                            RewardRow("2x Diamond Surge Booster", "x${summary.boosterMultiplier}")
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TOTAL FREE DIAMONDS",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Diamond,
                                    contentDescription = null,
                                    tint = DiamondCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "+${summary.totalDiamondsEarned}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = DiamondCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BlazeOrange,
                        contentColor = BgObsidian
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("collect_match_rewards_button")
                ) {
                    Text(
                        text = "COLLECT & RETURN TO LOBBY",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun RewardRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
    }
}

private fun DrawScope.drawStormRing(cx: Float, cy: Float, radius: Float) {
    // Subtle ring glow + boundary
    drawCircle(
        color = DiamondCyan.copy(alpha = 0.7f),
        radius = radius,
        center = Offset(cx, cy),
        style = Stroke(width = 4f)
    )
    drawCircle(
        color = ZoneCrimson.copy(alpha = 0.25f),
        radius = radius + 1200f,
        center = Offset(cx, cy),
        style = Stroke(width = 2400f)
    )
}

private fun DrawScope.drawLootMarker(x: Float, y: Float, type: LootType) {
    when (type) {
        LootType.DIAMOND_CRATE -> {
            drawCircle(color = DiamondCyan.copy(alpha = 0.25f), radius = 28f, center = Offset(x, y))
            val path = Path().apply {
                moveTo(x, y - 16f)
                lineTo(x + 14f, y)
                lineTo(x, y + 16f)
                lineTo(x - 14f, y)
                close()
            }
            drawPath(path = path, color = DiamondCyan)
            drawPath(path = path, color = Color.White, style = Stroke(width = 2.5f))
        }
        LootType.MEDKIT -> {
            drawRect(
                color = LootEmerald,
                topLeft = Offset(x - 11f, y - 11f),
                size = Size(22f, 22f)
            )
            drawLine(Color.White, Offset(x - 6f, y), Offset(x + 6f, y), strokeWidth = 3f)
            drawLine(Color.White, Offset(x, y - 6f), Offset(x, y + 6f), strokeWidth = 3f)
        }
        LootType.SHIELD -> {
            drawCircle(color = Color(0xFF38BDF8), radius = 11f, center = Offset(x, y))
            drawCircle(color = Color.White, radius = 11f, center = Offset(x, y), style = Stroke(width = 2f))
        }
        else -> {
            val col = when (type) {
                LootType.WEAPON_SMG -> WeaponTier.SMG.color
                LootType.WEAPON_AR -> WeaponTier.AR.color
                LootType.WEAPON_SHOTGUN -> WeaponTier.SHOTGUN.color
                LootType.WEAPON_SNIPER -> WeaponTier.SNIPER.color
                else -> Color.Gray
            }
            drawRoundRect(
                color = col,
                topLeft = Offset(x - 13f, y - 7f),
                size = Size(26f, 14f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )
        }
    }
}

private fun DrawScope.drawFighter(
    cx: Float,
    cy: Float,
    angleRad: Float,
    bodyColor: Color,
    accentColor: Color,
    hpRatio: Float,
    shieldRatio: Float,
    isPlayer: Boolean,
    isDashing: Boolean = false
) {
    if (isPlayer) {
        drawCircle(
            color = accentColor.copy(alpha = if (isDashing) 0.45f else 0.22f),
            radius = if (isDashing) 32f else 26f,
            center = Offset(cx, cy)
        )
    }

    rotate(degrees = angleRad * 180f / PI.toFloat(), pivot = Offset(cx, cy)) {
        // Weapon barrel
        drawLine(
            color = Color(0xFFCBD5E1),
            start = Offset(cx + 8f, cy),
            end = Offset(cx + 26f, cy),
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )
        // Fighter body
        drawCircle(color = bodyColor, radius = 16f, center = Offset(cx, cy))
        drawCircle(color = accentColor, radius = 16f, center = Offset(cx, cy), style = Stroke(width = 3f))
        // Visor stripe
        drawCircle(color = accentColor, radius = 5f, center = Offset(cx + 6f, cy))
    }

    // Mini health bar above fighter
    val barW = 36f
    val barLeft = cx - barW / 2f
    val barTop = cy - 28f
    drawRect(color = Color.Black.copy(alpha = 0.65f), topLeft = Offset(barLeft, barTop), size = Size(barW, 5f))
    drawRect(
        color = if (isPlayer) LootEmerald else ZoneCrimson,
        topLeft = Offset(barLeft, barTop),
        size = Size(barW * hpRatio, 5f)
    )
    if (shieldRatio > 0f) {
        drawRect(
            color = DiamondCyan,
            topLeft = Offset(barLeft, barTop - 4f),
            size = Size(barW * shieldRatio, 3f)
        )
    }
}
