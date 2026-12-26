package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.GameCatalog
import com.example.data.UserProfile
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class WeaponTier(
    val displayName: String,
    val damage: Float,
    val fireIntervalSec: Float,
    val range: Float,
    val projectileSpeed: Float,
    val pellets: Int,
    val spreadRad: Float,
    val color: Color
) {
    PISTOL("P-9 Sidearm", 18f, 0.36f, 340f, 640f, 1, 0.04f, Color(0xFF94A3B8)),
    SMG("MP-X Rapid", 14f, 0.16f, 360f, 700f, 1, 0.11f, Color(0xFF00E5FF)),
    AR("SCAR-V Rifle", 24f, 0.22f, 440f, 780f, 1, 0.05f, Color(0xFFA855F7)),
    SHOTGUN("Blaze-12 SG", 15f, 0.58f, 260f, 650f, 3, 0.22f, Color(0xFFFF6B1A)),
    SNIPER("Valkyrie Rail", 52f, 0.78f, 540f, 960f, 1, 0.01f, Color(0xFFFFB800))
}

enum class LootType {
    MEDKIT,
    SHIELD,
    DIAMOND_CRATE,
    WEAPON_SMG,
    WEAPON_AR,
    WEAPON_SHOTGUN,
    WEAPON_SNIPER
}

data class LootItem(
    val id: Int,
    val x: Float,
    val y: Float,
    val type: LootType
)

data class BotFighter(
    val id: Int,
    val name: String,
    val x: Float,
    val y: Float,
    val hp: Float,
    val maxHp: Float,
    val shield: Float,
    val weapon: WeaponTier,
    val aimAngle: Float,
    val fireCooldown: Float,
    val moveAngle: Float,
    val wanderTimer: Float,
    val color: Color
)

data class Projectile(
    val id: Int,
    val ownerIsPlayer: Boolean,
    val ownerId: Int,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val damage: Float,
    val distanceLeft: Float,
    val color: Color
)

data class FloatingCallout(
    val id: Int,
    val x: Float,
    val y: Float,
    val text: String,
    val color: Color,
    val ttl: Float
)

data class MatchState(
    val worldWidth: Float = 1200f,
    val worldHeight: Float = 1600f,
    val playerX: Float = 600f,
    val playerY: Float = 800f,
    val playerAimAngle: Float = -PI.toFloat() / 2f,
    val playerHp: Float = 100f,
    val playerMaxHp: Float = 100f,
    val playerShield: Float = 0f,
    val playerMaxShield: Float = 100f,
    val playerWeapon: WeaponTier = WeaponTier.PISTOL,
    val playerFireCooldown: Float = 0f,
    val playerDashCooldown: Float = 0f,
    val playerDashTimer: Float = 0f,
    val playerSpeed: Float = 225f,
    val damageMultiplier: Float = 1f,
    val fireRateMultiplier: Float = 1f,
    val doubleDiamondsActive: Boolean = false,
    val skinPrimaryColor: Color = Color(0xFF334155),
    val skinAccentColor: Color = Color(0xFF94A3B8),
    val medkits: Int = 1,
    val eliminations: Int = 0,
    val cratesLooted: Int = 0,
    val liveDiamondsEarned: Int = 0,
    val zoneCenterX: Float = 600f,
    val zoneCenterY: Float = 800f,
    val zoneRadius: Float = 780f,
    val targetZoneRadius: Float = 780f,
    val nextDropTimer: Float = 8f,
    val elapsedSeconds: Float = 0f,
    val totalPlayers: Int = 12,
    val bots: List<BotFighter> = emptyList(),
    val loot: List<LootItem> = emptyList(),
    val projectiles: List<Projectile> = emptyList(),
    val callouts: List<FloatingCallout> = emptyList(),
    val feedMessage: String = "Drop confirmed! Loot gear and survive the zone.",
    val isOutsideZone: Boolean = false,
    val isFinished: Boolean = false,
    val placement: Int = 12,
    val nextEntityId: Int = 100
) {
    val aliveCount: Int get() = bots.size + if (playerHp > 0f) 1 else 0
}

object MatchEngine {

    private val botNames = listOf(
        "Kobra_99", "ViperX", "NovaZero", "ApexGhost", "BlazeFox",
        "ShadowK", "Volt77", "TitanRex", "SirenSky", "OnyxWolf", "RazorEdge"
    )

    private val botColors = listOf(
        Color(0xFFEF4444),
        Color(0xFFF97316),
        Color(0xFFEAB308),
        Color(0xFFEC4899),
        Color(0xFF8B5CF6)
    )

    fun createInitialMatch(profile: UserProfile): MatchState {
        val rng = Random(System.currentTimeMillis())
        val skin = GameCatalog.skinById(profile.equippedSkinId)
        val hasShieldBoost = profile.boostTitaniumVest > 0L
        val hasRadarBoost = profile.boostRadarPulse > 0L
        val hasRapidBoost = profile.boostRapidReload > 0L
        val hasDoubleDiamonds = profile.boostDoubleDiamonds > 0L

        val playerStartX = 600f + rng.nextFloat() * 140f - 70f
        val playerStartY = 800f + rng.nextFloat() * 140f - 70f

        val zoneCenterX = 560f + rng.nextFloat() * 80f
        val zoneCenterY = 760f + rng.nextFloat() * 80f

        var entityId = 1
        val bots = botNames.mapIndexed { idx, name ->
            val angle = (2f * PI.toFloat() * idx) / botNames.size
            val dist = 280f + rng.nextFloat() * 340f
            val bx = (zoneCenterX + cos(angle) * dist).coerceIn(90f, 1110f)
            val by = (zoneCenterY + sin(angle) * dist).coerceIn(90f, 1510f)
            val startingWeapon = when (idx % 3) {
                0 -> WeaponTier.PISTOL
                1 -> WeaponTier.SMG
                else -> WeaponTier.AR
            }
            BotFighter(
                id = entityId++,
                name = name,
                x = bx,
                y = by,
                hp = 90f,
                maxHp = 90f,
                shield = if (idx % 3 == 0) 20f else 0f,
                weapon = startingWeapon,
                aimAngle = rng.nextFloat() * 2f * PI.toFloat(),
                fireCooldown = 0.6f + rng.nextFloat() * 0.8f,
                moveAngle = rng.nextFloat() * 2f * PI.toFloat(),
                wanderTimer = 1f + rng.nextFloat() * 2f,
                color = botColors[idx % botColors.size]
            )
        }

        val initialLoot = mutableListOf<LootItem>()
        val lootPool = listOf(
            LootType.WEAPON_SMG,
            LootType.WEAPON_AR,
            LootType.WEAPON_SHOTGUN,
            LootType.WEAPON_SNIPER,
            LootType.MEDKIT,
            LootType.MEDKIT,
            LootType.SHIELD,
            LootType.DIAMOND_CRATE
        )
        repeat(18) { i ->
            val lx = 110f + rng.nextFloat() * 980f
            val ly = 130f + rng.nextFloat() * 1340f
            initialLoot.add(
                LootItem(
                    id = entityId++,
                    x = lx,
                    y = ly,
                    type = lootPool[i % lootPool.size]
                )
            )
        }

        return MatchState(
            playerX = playerStartX,
            playerY = playerStartY,
            playerShield = if (hasShieldBoost) 50f else 0f,
            playerSpeed = if (hasRadarBoost) 260f else 225f,
            damageMultiplier = if (hasRapidBoost) 1.25f else 1f,
            fireRateMultiplier = if (hasRapidBoost) 1.25f else 1f,
            doubleDiamondsActive = hasDoubleDiamonds,
            skinPrimaryColor = skin.primaryColor,
            skinAccentColor = skin.accentColor,
            medkits = if (hasRadarBoost) 2 else 1,
            zoneCenterX = zoneCenterX,
            zoneCenterY = zoneCenterY,
            bots = bots,
            loot = initialLoot,
            nextEntityId = entityId
        )
    }

    fun step(
        state: MatchState,
        dt: Float,
        moveX: Float,
        moveY: Float,
        firing: Boolean,
        dashTriggered: Boolean,
        healTriggered: Boolean
    ): MatchState {
        if (state.isFinished) return state

        val clampedDt = dt.coerceIn(0.005f, 0.05f)
        val rng = Random.Default
        var nextId = state.nextEntityId

        val elapsed = state.elapsedSeconds + clampedDt
        // Shrinking safe zone over ~70 seconds
        val targetRadius = when {
            elapsed < 12f -> 760f
            elapsed < 28f -> 520f
            elapsed < 46f -> 320f
            elapsed < 64f -> 185f
            else -> 115f
        }
        val zoneRadius = max(targetRadius, state.zoneRadius - 22f * clampedDt)

        // Player dash & movement
        var dashCooldown = max(0f, state.playerDashCooldown - clampedDt)
        var dashTimer = max(0f, state.playerDashTimer - clampedDt)
        if (dashTriggered && dashCooldown <= 0f) {
            dashTimer = 0.22f
            dashCooldown = 3.0f
        }
        val speedBoost = if (dashTimer > 0f) 2.25f else 1f
        val moveMag = hypot(moveX, moveY)
        val normMx = if (moveMag > 0.08f) moveX / max(1f, moveMag) else 0f
        val normMy = if (moveMag > 0.08f) moveY / max(1f, moveMag) else 0f

        var px = (state.playerX + normMx * state.playerSpeed * speedBoost * clampedDt)
            .coerceIn(40f, state.worldWidth - 40f)
        var py = (state.playerY + normMy * state.playerSpeed * speedBoost * clampedDt)
            .coerceIn(40f, state.worldHeight - 40f)

        // Medkit heal
        var playerHp = state.playerHp
        var playerShield = state.playerShield
        var medkits = state.medkits
        var feedMessage = state.feedMessage
        val callouts = state.callouts
            .mapNotNull { c ->
                val rem = c.ttl - clampedDt
                if (rem > 0f) c.copy(y = c.y - 22f * clampedDt, ttl = rem) else null
            }
            .toMutableList()

        if (healTriggered && medkits > 0 && playerHp < state.playerMaxHp) {
            medkits -= 1
            val healed = min(state.playerMaxHp - playerHp, 45f)
            playerHp += healed
            callouts.add(FloatingCallout(nextId++, px, py - 26f, "+${healed.toInt()} HP", Color(0xFF10B981), 1.1f))
            feedMessage = "Medkit used (+${healed.toInt()} HP)"
        }

        // Auto-aim to nearest bot in weapon range when firing, else face movement
        val nearestBot = state.bots.minByOrNull { hypot(it.x - px, it.y - py) }
        val aimAngle = if (nearestBot != null && hypot(nearestBot.x - px, nearestBot.y - py) <= state.playerWeapon.range * 1.15f) {
            atan2(nearestBot.y - py, nearestBot.x - px)
        } else if (moveMag > 0.15f) {
            atan2(normMy, normMx)
        } else {
            state.playerAimAngle
        }

        // Loot pickup
        val remainingLoot = mutableListOf<LootItem>()
        var weapon = state.playerWeapon
        var cratesLooted = state.cratesLooted
        var liveDiamonds = state.liveDiamondsEarned
        val diamondMult = if (state.doubleDiamondsActive) 2 else 1

        for (item in state.loot) {
            val d = hypot(item.x - px, item.y - py)
            if (d < 42f) {
                when (item.type) {
                    LootType.MEDKIT -> {
                        medkits += 1
                        callouts.add(FloatingCallout(nextId++, px, py - 24f, "+1 Medkit", Color(0xFF10B981), 1.0f))
                    }
                    LootType.SHIELD -> {
                        playerShield = min(state.playerMaxShield, playerShield + 35f)
                        callouts.add(FloatingCallout(nextId++, px, py - 24f, "+35 Shield", Color(0xFF38BDF8), 1.0f))
                    }
                    LootType.DIAMOND_CRATE -> {
                        cratesLooted += 1
                        val gained = 10 * diamondMult
                        liveDiamonds += gained
                        playerShield = min(state.playerMaxShield, playerShield + 20f)
                        if (weapon == WeaponTier.PISTOL || weapon == WeaponTier.SMG) {
                            weapon = WeaponTier.AR
                        }
                        callouts.add(FloatingCallout(nextId++, px, py - 28f, "+$gained 💎 CRATE", Color(0xFF00E5FF), 1.4f))
                        feedMessage = "Diamond Supply Crate looted! +$gained 💎"
                    }
                    LootType.WEAPON_SMG -> {
                        if (weapon.ordinal < WeaponTier.SMG.ordinal) {
                            weapon = WeaponTier.SMG
                            callouts.add(FloatingCallout(nextId++, px, py - 24f, weapon.displayName, weapon.color, 1.1f))
                        }
                    }
                    LootType.WEAPON_AR -> {
                        if (weapon.ordinal < WeaponTier.AR.ordinal) {
                            weapon = WeaponTier.AR
                            callouts.add(FloatingCallout(nextId++, px, py - 24f, weapon.displayName, weapon.color, 1.1f))
                        }
                    }
                    LootType.WEAPON_SHOTGUN -> {
                        weapon = WeaponTier.SHOTGUN
                        callouts.add(FloatingCallout(nextId++, px, py - 24f, weapon.displayName, weapon.color, 1.1f))
                    }
                    LootType.WEAPON_SNIPER -> {
                        weapon = WeaponTier.SNIPER
                        callouts.add(FloatingCallout(nextId++, px, py - 24f, weapon.displayName, weapon.color, 1.1f))
                    }
                }
            } else {
                remainingLoot.add(item)
            }
        }

        // Periodic Airdrop Diamond Crate spawn inside safe zone
        var nextDropTimer = state.nextDropTimer - clampedDt
        if (nextDropTimer <= 0f) {
            nextDropTimer = 11f
            val dropAngle = rng.nextFloat() * 2f * PI.toFloat()
            val dropDist = rng.nextFloat() * max(40f, zoneRadius * 0.65f)
            val dx = (state.zoneCenterX + cos(dropAngle) * dropDist).coerceIn(80f, state.worldWidth - 80f)
            val dy = (state.zoneCenterY + sin(dropAngle) * dropDist).coerceIn(80f, state.worldHeight - 80f)
            remainingLoot.add(LootItem(nextId++, dx, dy, LootType.DIAMOND_CRATE))
            feedMessage = "Airdrop inbound! Grab the cyan Diamond Crate!"
        }

        // Player firing
        var playerFireCd = max(0f, state.playerFireCooldown - clampedDt)
        val newProjectiles = mutableListOf<Projectile>()
        if (firing && playerFireCd <= 0f) {
            playerFireCd = weapon.fireIntervalSec / state.fireRateMultiplier
            repeat(weapon.pellets) { pelletIdx ->
                val offset = if (weapon.pellets == 1) {
                    (rng.nextFloat() - 0.5f) * weapon.spreadRad
                } else {
                    (pelletIdx - 1) * weapon.spreadRad * 0.75f
                }
                val shotAngle = aimAngle + offset
                newProjectiles.add(
                    Projectile(
                        id = nextId++,
                        ownerIsPlayer = true,
                        ownerId = 0,
                        x = px + cos(shotAngle) * 20f,
                        y = py + sin(shotAngle) * 20f,
                        vx = cos(shotAngle) * weapon.projectileSpeed,
                        vy = sin(shotAngle) * weapon.projectileSpeed,
                        damage = weapon.damage * state.damageMultiplier,
                        distanceLeft = weapon.range,
                        color = weapon.color
                    )
                )
            }
        }

        // Update bots AI
        val updatedBots = mutableListOf<BotFighter>()
        for (bot in state.bots) {
            val distFromZone = hypot(bot.x - state.zoneCenterX, bot.y - state.zoneCenterY)
            var bMoveAngle = bot.moveAngle
            var bWander = bot.wanderTimer - clampedDt
            if (distFromZone > zoneRadius * 0.82f) {
                bMoveAngle = atan2(state.zoneCenterY - bot.y, state.zoneCenterX - bot.x)
            } else if (bWander <= 0f) {
                bWander = 1.4f + rng.nextFloat() * 2.0f
                bMoveAngle = rng.nextFloat() * 2f * PI.toFloat()
            }

            val botSpeed = 128f
            val bx = (bot.x + cos(bMoveAngle) * botSpeed * clampedDt).coerceIn(50f, state.worldWidth - 50f)
            val by = (bot.y + sin(bMoveAngle) * botSpeed * clampedDt).coerceIn(50f, state.worldHeight - 50f)

            // Find closest target (player or another bot)
            val distPlayer = hypot(px - bx, py - by)
            val otherBot = state.bots.filter { it.id != bot.id }.minByOrNull { hypot(it.x - bx, it.y - by) }
            val distOtherBot = otherBot?.let { hypot(it.x - bx, it.y - by) } ?: Float.MAX_VALUE

            var bAim = bMoveAngle
            var bFireCd = max(0f, bot.fireCooldown - clampedDt)
            val engagePlayer = distPlayer <= distOtherBot && distPlayer < bot.weapon.range
            val engageOther = otherBot != null && distOtherBot < distPlayer && distOtherBot < bot.weapon.range

            if (engagePlayer) {
                bAim = atan2(py - by, px - bx)
                if (bFireCd <= 0f) {
                    bFireCd = bot.weapon.fireIntervalSec * 1.95f
                    val shotAngle = bAim + (rng.nextFloat() - 0.5f) * 0.16f
                    newProjectiles.add(
                        Projectile(
                            id = nextId++,
                            ownerIsPlayer = false,
                            ownerId = bot.id,
                            x = bx + cos(shotAngle) * 18f,
                            y = by + sin(shotAngle) * 18f,
                            vx = cos(shotAngle) * (bot.weapon.projectileSpeed * 0.72f),
                            vy = sin(shotAngle) * (bot.weapon.projectileSpeed * 0.72f),
                            damage = bot.weapon.damage * 0.42f,
                            distanceLeft = bot.weapon.range,
                            color = Color(0xFFF43F5E)
                        )
                    )
                }
            } else if (engageOther && otherBot != null) {
                bAim = atan2(otherBot.y - by, otherBot.x - bx)
                if (bFireCd <= 0f) {
                    bFireCd = bot.weapon.fireIntervalSec * 1.85f
                    val shotAngle = bAim + (rng.nextFloat() - 0.5f) * 0.14f
                    newProjectiles.add(
                        Projectile(
                            id = nextId++,
                            ownerIsPlayer = false,
                            ownerId = bot.id,
                            x = bx + cos(shotAngle) * 18f,
                            y = by + sin(shotAngle) * 18f,
                            vx = cos(shotAngle) * (bot.weapon.projectileSpeed * 0.74f),
                            vy = sin(shotAngle) * (bot.weapon.projectileSpeed * 0.74f),
                            damage = bot.weapon.damage * 0.55f,
                            distanceLeft = bot.weapon.range,
                            color = Color(0xFFFB7185)
                        )
                    )
                }
            }

            // Storm damage to bots
            var bHp = bot.hp
            if (hypot(bx - state.zoneCenterX, by - state.zoneCenterY) > zoneRadius) {
                bHp -= 8f * clampedDt
            }
            if (bHp > 0f) {
                updatedBots.add(
                    bot.copy(
                        x = bx,
                        y = by,
                        hp = bHp,
                        aimAngle = bAim,
                        fireCooldown = bFireCd,
                        moveAngle = bMoveAngle,
                        wanderTimer = bWander
                    )
                )
            }
        }

        // Advance projectiles & resolve collisions
        val activeProjectiles = mutableListOf<Projectile>()
        val botMap = updatedBots.associateBy { it.id }.toMutableMap()
        var eliminations = state.eliminations

        for (proj in state.projectiles + newProjectiles) {
            val nx = proj.x + proj.vx * clampedDt
            val ny = proj.y + proj.vy * clampedDt
            val stepDist = hypot(proj.vx * clampedDt, proj.vy * clampedDt)
            val remDist = proj.distanceLeft - stepDist
            if (remDist <= 0f || nx < 0f || nx > state.worldWidth || ny < 0f || ny > state.worldHeight) {
                continue
            }

            var hit = false
            if (!proj.ownerIsPlayer && hypot(nx - px, ny - py) < 20f && dashTimer <= 0f) {
                hit = true
                val shieldAbsorb = min(playerShield, proj.damage * 0.7f)
                playerShield -= shieldAbsorb
                val hpDmg = proj.damage - shieldAbsorb
                playerHp = max(0f, playerHp - hpDmg)
            } else {
                val targetBot = botMap.values.firstOrNull { bot ->
                    bot.id != proj.ownerId && hypot(nx - bot.x, ny - bot.y) < 20f
                }
                if (targetBot != null) {
                    hit = true
                    val shieldAbsorb = min(targetBot.shield, proj.damage * 0.6f)
                    val newShield = targetBot.shield - shieldAbsorb
                    val newHp = targetBot.hp - (proj.damage - shieldAbsorb)
                    if (newHp <= 0f) {
                        botMap.remove(targetBot.id)
                        remainingLoot.add(LootItem(nextId++, targetBot.x, targetBot.y, LootType.MEDKIT))
                        if (proj.ownerIsPlayer) {
                            eliminations += 1
                            val gained = 4 * diamondMult
                            liveDiamonds += gained
                            callouts.add(
                                FloatingCallout(
                                    nextId++,
                                    targetBot.x,
                                    targetBot.y - 24f,
                                    "ELIM! +$gained 💎",
                                    Color(0xFFFFB800),
                                    1.4f
                                )
                            )
                            feedMessage = "Eliminated ${targetBot.name}! +$gained 💎"
                        } else {
                            feedMessage = "${targetBot.name} eliminated in the zone"
                        }
                    } else {
                        botMap[targetBot.id] = targetBot.copy(hp = newHp, shield = newShield)
                    }
                }
            }

            if (!hit) {
                activeProjectiles.add(proj.copy(x = nx, y = ny, distanceLeft = remDist))
            }
        }

        // Storm damage to player
        val playerOutside = hypot(px - state.zoneCenterX, py - state.zoneCenterY) > zoneRadius
        if (playerOutside) {
            playerHp = max(0f, playerHp - 6.5f * clampedDt)
        }

        val finalBots = botMap.values.toList()
        val playerDead = playerHp <= 0f
        val playerWon = !playerDead && finalBots.isEmpty()
        val finished = playerDead || playerWon
        val finalPlacement = when {
            playerWon -> 1
            playerDead -> finalBots.size + 1
            else -> finalBots.size + 1
        }

        return state.copy(
            playerX = px,
            playerY = py,
            playerAimAngle = aimAngle,
            playerHp = playerHp,
            playerShield = playerShield,
            playerWeapon = weapon,
            playerFireCooldown = playerFireCd,
            playerDashCooldown = dashCooldown,
            playerDashTimer = dashTimer,
            medkits = medkits,
            eliminations = eliminations,
            cratesLooted = cratesLooted,
            liveDiamondsEarned = liveDiamonds,
            zoneRadius = zoneRadius,
            targetZoneRadius = targetRadius,
            nextDropTimer = nextDropTimer,
            elapsedSeconds = elapsed,
            bots = finalBots,
            loot = remainingLoot,
            projectiles = activeProjectiles,
            callouts = callouts,
            feedMessage = feedMessage,
            isOutsideZone = playerOutside,
            isFinished = finished,
            placement = finalPlacement,
            nextEntityId = nextId
        )
    }
}
