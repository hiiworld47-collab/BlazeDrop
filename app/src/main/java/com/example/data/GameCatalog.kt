package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class ShopCategory(val label: String) {
    ALL("All"),
    SKIN("Skins"),
    BOOSTER("Boosters"),
    AVATAR("Avatars")
}

enum class ItemRarity(val label: String, val colorHex: Long) {
    COMMON("Standard", 0xFF94A3B8),
    RARE("Rare", 0xFF00E5FF),
    EPIC("Epic", 0xFFA855F7),
    LEGENDARY("Legendary", 0xFFFFB800)
}

data class CosmeticSkin(
    val id: String,
    val name: String,
    val subtitle: String,
    val priceDiamonds: Int,
    val rarity: ItemRarity,
    val primaryColor: Color,
    val accentColor: Color,
    @DrawableRes val showcaseDrawable: Int? = null
)

data class TemporaryBooster(
    val id: String,
    val name: String,
    val description: String,
    val priceDiamonds: Int,
    val chargesGranted: Int,
    val rarity: ItemRarity,
    val accentColor: Color
)

data class ExclusiveAvatar(
    val id: String,
    val name: String,
    val subtitle: String,
    val priceDiamonds: Int,
    val rarity: ItemRarity,
    val primaryColor: Color,
    val accentColor: Color,
    @DrawableRes val portraitDrawable: Int? = null
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val rewardDiamonds: Int,
    val target: Int,
    val progressSelector: (UserProfile) -> Int
)

object GameCatalog {

    val dailyStreakRewards = listOf(15, 25, 35, 50, 65, 85, 150)

    val skins = listOf(
        CosmeticSkin(
            id = "skin_recruit",
            name = "Obsidian Recruit",
            subtitle = "Standard tactical combat rig",
            priceDiamonds = 0,
            rarity = ItemRarity.COMMON,
            primaryColor = Color(0xFF334155),
            accentColor = Color(0xFF94A3B8)
        ),
        CosmeticSkin(
            id = "skin_inferno",
            name = "Inferno Striker",
            subtitle = "Kinetic exo-plate with ember visor",
            priceDiamonds = 80,
            rarity = ItemRarity.EPIC,
            primaryColor = Color(0xFFFF6B1A),
            accentColor = Color(0xFFFFB800),
            showcaseDrawable = R.drawable.img_skin_inferno
        ),
        CosmeticSkin(
            id = "skin_cyber_cyan",
            name = "Neon Specter",
            subtitle = "Cryo-weave stealth chassis",
            priceDiamonds = 110,
            rarity = ItemRarity.RARE,
            primaryColor = Color(0xFF00E5FF),
            accentColor = Color(0xFF38BDF8)
        ),
        CosmeticSkin(
            id = "skin_crimson_phantom",
            name = "Crimson Phantom",
            subtitle = "Void-forged amethyst & ruby rig",
            priceDiamonds = 150,
            rarity = ItemRarity.EPIC,
            primaryColor = Color(0xFFEF4444),
            accentColor = Color(0xFFA855F7)
        ),
        CosmeticSkin(
            id = "skin_solar_vanguard",
            name = "Solar Vanguard",
            subtitle = "Apex champion gilded exoskeleton",
            priceDiamonds = 200,
            rarity = ItemRarity.LEGENDARY,
            primaryColor = Color(0xFFFFB800),
            accentColor = Color(0xFFFF6B1A)
        )
    )

    val boosters = listOf(
        TemporaryBooster(
            id = "boost_double_diamonds",
            name = "2x Diamond Surge",
            description = "Doubles all free diamonds earned for your next 3 matches.",
            priceDiamonds = 35,
            chargesGranted = 3,
            rarity = ItemRarity.LEGENDARY,
            accentColor = Color(0xFF00E5FF)
        ),
        TemporaryBooster(
            id = "boost_titanium_vest",
            name = "Titanium Exo-Shield",
            description = "Drop into your next 2 matches with +50 bonus Shield Armor.",
            priceDiamonds = 25,
            chargesGranted = 2,
            rarity = ItemRarity.RARE,
            accentColor = Color(0xFF38BDF8)
        ),
        TemporaryBooster(
            id = "boost_radar_pulse",
            name = "Tactical Zone Radar",
            description = "+15% sprint speed and an extra Medkit for your next 3 matches.",
            priceDiamonds = 30,
            chargesGranted = 3,
            rarity = ItemRarity.RARE,
            accentColor = Color(0xFF10B981)
        ),
        TemporaryBooster(
            id = "boost_rapid_reload",
            name = "Overclocked Mag",
            description = "+25% fire rate and weapon damage for your next 2 matches.",
            priceDiamonds = 40,
            chargesGranted = 2,
            rarity = ItemRarity.EPIC,
            accentColor = Color(0xFFFF6B1A)
        )
    )

    val avatars = listOf(
        ExclusiveAvatar(
            id = "avatar_rookie",
            name = "Tactical Scout",
            subtitle = "Default squad emblem",
            priceDiamonds = 0,
            rarity = ItemRarity.COMMON,
            primaryColor = Color(0xFF334155),
            accentColor = Color(0xFF94A3B8)
        ),
        ExclusiveAvatar(
            id = "avatar_apex",
            name = "Apex Helmet",
            subtitle = "Prismatic cyber commander helm",
            priceDiamonds = 60,
            rarity = ItemRarity.EPIC,
            primaryColor = Color(0xFF00E5FF),
            accentColor = Color(0xFFFF6B1A),
            portraitDrawable = R.drawable.img_avatar_apex
        ),
        ExclusiveAvatar(
            id = "avatar_wolf",
            name = "Cyber Wolf",
            subtitle = "Midnight pack striker insignia",
            priceDiamonds = 90,
            rarity = ItemRarity.RARE,
            primaryColor = Color(0xFF38BDF8),
            accentColor = Color(0xFFA855F7)
        ),
        ExclusiveAvatar(
            id = "avatar_phoenix",
            name = "Blaze Phoenix",
            subtitle = "Rising solar flame crest",
            priceDiamonds = 130,
            rarity = ItemRarity.EPIC,
            primaryColor = Color(0xFFFF6B1A),
            accentColor = Color(0xFFFFB800)
        ),
        ExclusiveAvatar(
            id = "avatar_crown",
            name = "Diamond Sovereign",
            subtitle = "Royal apex survivor sigil",
            priceDiamonds = 180,
            rarity = ItemRarity.LEGENDARY,
            primaryColor = Color(0xFFFFB800),
            accentColor = Color(0xFF00E5FF)
        )
    )

    val achievements = listOf(
        AchievementDef(
            id = "first_drop",
            title = "First Drop",
            description = "Complete your first survival match in BlazeDrop.",
            rewardDiamonds = 20,
            target = 1,
            progressSelector = { it.matchesPlayed.toInt() }
        ),
        AchievementDef(
            id = "first_victory",
            title = "Blaze Victory",
            description = "Finish #1 as the last striker standing.",
            rewardDiamonds = 60,
            target = 1,
            progressSelector = { it.matchesWon.toInt() }
        ),
        AchievementDef(
            id = "sharpshooter_10",
            title = "Sharpshooter",
            description = "Eliminate 10 opponents across matches.",
            rewardDiamonds = 40,
            target = 10,
            progressSelector = { it.totalEliminations.toInt() }
        ),
        AchievementDef(
            id = "crate_hunter_10",
            title = "Supply Raider",
            description = "Loot 10 diamond supply crates on the island.",
            rewardDiamonds = 45,
            target = 10,
            progressSelector = { it.cratesLooted.toInt() }
        ),
        AchievementDef(
            id = "streak_3",
            title = "Dedicated Striker",
            description = "Reach a 3-day free daily login streak.",
            rewardDiamonds = 55,
            target = 3,
            progressSelector = { it.loginStreak.toInt() }
        ),
        AchievementDef(
            id = "collector_3",
            title = "Armory Collector",
            description = "Unlock 3 cosmetic skins or exclusive avatars in the shop.",
            rewardDiamonds = 50,
            target = 3,
            progressSelector = {
                (it.ownedSkins.size - 1).coerceAtLeast(0) + (it.ownedAvatars.size - 1).coerceAtLeast(0)
            }
        ),
        AchievementDef(
            id = "veteran_5",
            title = "Zone Champion",
            description = "Win 5 battle royale matches.",
            rewardDiamonds = 120,
            target = 5,
            progressSelector = { it.matchesWon.toInt() }
        ),
        AchievementDef(
            id = "unstoppable_50",
            title = "Unstoppable Force",
            description = "Score 50 total eliminations across matches.",
            rewardDiamonds = 150,
            target = 50,
            progressSelector = { it.totalEliminations.toInt() }
        )
    )

    fun skinById(id: String): CosmeticSkin = skins.firstOrNull { it.id == id } ?: skins.first()
    fun avatarById(id: String): ExclusiveAvatar = avatars.firstOrNull { it.id == id } ?: avatars.first()
    fun boosterById(id: String): TemporaryBooster? = boosters.firstOrNull { it.id == id }
}
