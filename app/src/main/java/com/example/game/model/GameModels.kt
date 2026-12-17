package com.example.game.model

enum class AppLanguage(val code: String, val displayName: String) {
    UZ("uz", "O'zbekcha"),
    RU("ru", "Русский"),
    EN("en", "English")
}

enum class GraphicsQuality(val particleLimit: Int, val shadowEnabled: Boolean, val outlineEnabled: Boolean, val resolutionScale: Float) {
    ULTRA(particleLimit = 180, shadowEnabled = true, outlineEnabled = true, resolutionScale = 1.0f),
    HIGH(particleLimit = 110, shadowEnabled = true, outlineEnabled = true, resolutionScale = 0.85f),
    MEDIUM(particleLimit = 55, shadowEnabled = false, outlineEnabled = false, resolutionScale = 0.72f)
}

enum class TargetFps(val hz: Int) {
    FPS_30(30),
    FPS_60(60),
    FPS_120(120)
}

enum class HairStyle {
    SPIKY,
    DUCKBUTT,
    SHORT_BOB,
    LONG_STRAIGHT,
    WILD_MANE,
    PONYTAIL,
    CROWN_HORNS,
    MASKED_SPIKY,
    SLICK_BACK,
    HOOD_CLOAK
}

enum class AuraStyle {
    NINE_TAILS_FLAME,
    CURSE_SUSANOO,
    HUNDRED_HEALINGS,
    BYAKUGAN_LION,
    BEAST_FANG,
    SHADOW_POSSESSION,
    BUTTERFLY_CHAKRA,
    LIGHTNING_BLADE,
    MANGEKYO_CRIMSON,
    PERFECT_SUSANOO,
    KAMUI_VORTEX,
    WOOD_SAGE,
    WATER_DRAGON_AURA,
    FLYING_RAIJIN_GOLD,
    SAGE_TOAD,
    SNAKE_SAGE,
    RINNEGAN_GRAVITY,
    SAND_ARMOR,
    EIGHT_GATES_RED,
    EIGHT_TAILS_INK,
    CLAY_EXPLOSION,
    PUPPET_THREADS,
    OTSUKSUKI_DIVINE
}

enum class JutsuType {
    PROJECTILE,
    DASH_STRIKE,
    CLONE_SWARM,
    AREA_BLAST,
    DEFENSE_COUNTER,
    BEAM_BARRAGE
}

enum class ArenaId(
    val id: String,
    val skyTopHex: Long,
    val skyBottomHex: Long,
    val groundHex: Long,
    val groundAccentHex: Long,
    val propColorHex: Long,
    val ambientTheme: String
) {
    KONOHA_VILLAGE("konoha_village", 0xFF1A2A56, 0xFFE67E22, 0xFF8B7355, 0xFF5D4E37, 0xFF2E7D32, "KONOHA"),
    FOREST_OF_DEATH("forest_of_death", 0xFF0D2818, 0xFF1E4D2B, 0xFF2A3B22, 0xFF1A2615, 0xFF4E342E, "FOREST"),
    VALLEY_OF_THE_END("valley_of_the_end", 0xFF122342, 0xFF4B7BEC, 0xFF4A5568, 0xFF2D3748, 0xFF718096, "VALLEY"),
    TRAINING_FIELD("training_field", 0xFF1B4F72, 0xFF85C1E9, 0xFF3E7A38, 0xFF2D5A27, 0xFF795548, "TRAINING"),
    FOREST_ARENA("forest_arena", 0xFF143D2B, 0xFF52B788, 0xFF4F772D, 0xFF31572C, 0xFF6D4C41, "FOREST"),
    ROCKY_BATTLEFIELD("rocky_battlefield", 0xFF3D1C1A, 0xFFD35400, 0xFF7E513A, 0xFF543322, 0xFF8D6E63, "ROCKY"),
    HIDDEN_SAND("hidden_sand", 0xFF4A3012, 0xFFF39C12, 0xFFD4AC6E, 0xFFB08547, 0xFFA67C52, "SAND"),
    MOUNTAIN_BATTLEFIELD("mountain_battlefield", 0xFF1D1E3A, 0xFFC0392B, 0xFF4A4E69, 0xFF22223B, 0xFF6C757D, "MOUNTAIN")
}

data class LocalizedText(
    val uz: String,
    val ru: String,
    val en: String
) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.UZ -> uz
        AppLanguage.RU -> ru
        AppLanguage.EN -> en
    }
}

data class JutsuDef(
    val id: String,
    val name: LocalizedText,
    val description: LocalizedText,
    val chakraCost: Float,
    val cooldownSec: Float,
    val baseDamage: Float,
    val unlockLevel: Int,
    val type: JutsuType,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val effectScale: Float = 1.0f,
    val isUltimate: Boolean = false
)

data class SkinDef(
    val id: String,
    val characterId: String,
    val name: LocalizedText,
    val unlockCondition: LocalizedText,
    val costCoins: Int,
    val unlockRankStage: Int = 0,
    val tunicColorHex: Long,
    val pantsColorHex: Long,
    val accentColorHex: Long,
    val hairColorHex: Long,
    val skinColorHex: Long,
    val eyeGlowHex: Long,
    val cloakColorHex: Long = 0L,
    val hasCloak: Boolean = false,
    val headbandColorHex: Long = 0xFF243447
)

data class WeaponDef(
    val id: String,
    val name: LocalizedText,
    val description: LocalizedText,
    val costCoins: Int,
    val unlockLevel: Int,
    val attackBonus: Int,
    val speedBonus: Float,
    val chakraRegenBonus: Float,
    val colorHex: Long,
    val style: String
)

data class ShinobiDef(
    val id: String,
    val name: String,
    val title: LocalizedText,
    val isStarter: Boolean,
    val unlockCoins: Int,
    val unlockRankStage: Int,
    val baseHp: Float,
    val baseChakra: Float,
    val baseAttack: Float,
    val baseDefense: Float,
    val baseSpeed: Float,
    val fightingStyle: LocalizedText,
    val awakeningName: LocalizedText,
    val awakeningColorHex: Long,
    val auraStyle: AuraStyle,
    val hairStyle: HairStyle,
    val hasHeadband: Boolean,
    val voicePitchHz: Float,
    val jutsus: List<JutsuDef>,
    val ultimateJutsu: JutsuDef,
    val skins: List<SkinDef>
) {
    fun statsAtLevel(level: Int, equippedWeapon: WeaponDef?): CombatStats {
        val lvlFactor = (level.coerceIn(1, 100) - 1)
        val hp = baseHp + lvlFactor * 16f
        val chakra = baseChakra + lvlFactor * 1.4f
        val attack = baseAttack + lvlFactor * 1.9f + (equippedWeapon?.attackBonus ?: 0)
        val defense = baseDefense + lvlFactor * 1.1f
        val speed = baseSpeed + lvlFactor * 0.03f + (equippedWeapon?.speedBonus ?: 0f)
        val chakraRegen = 6.5f + (equippedWeapon?.chakraRegenBonus ?: 0f)
        return CombatStats(hp, chakra, attack, defense, speed, chakraRegen)
    }

    fun unlockedJutsus(level: Int): List<JutsuDef> = jutsus.filter { level >= it.unlockLevel }
}

data class CombatStats(
    val maxHp: Float,
    val maxChakra: Float,
    val attack: Float,
    val defense: Float,
    val speed: Float,
    val chakraRegenPerSec: Float
)

data class RankStageDef(
    val stage: Int,
    val opponentId: String,
    val arenaId: ArenaId,
    val aiDifficulty: AiDifficulty,
    val recommendedLevel: Int,
    val rewardXp: Int,
    val rewardCoins: Int,
    val title: LocalizedText
)

enum class AiDifficulty(val reactionSpeed: Float, val aggression: Float, val guardChance: Float, val jutsuChance: Float) {
    GENIN(0.45f, 0.35f, 0.18f, 0.25f),
    CHUNIN(0.65f, 0.55f, 0.32f, 0.45f),
    JONIN(0.84f, 0.72f, 0.48f, 0.65f),
    KAGE(0.96f, 0.88f, 0.62f, 0.82f)
}

enum class TrainingDummyBehavior {
    PASSIVE,
    AUTO_GUARD,
    COUNTER_ATTACK,
    AGGRESSIVE_AI
}

enum class BattleMode {
    RANK,
    CLASSIC,
    TRAINING,
    LAN_MULTIPLAYER
}

enum class MissionCategory {
    DAILY,
    COMBAT,
    RANK,
    TRAINING,
    ACHIEVEMENT
}

data class MissionDef(
    val id: String,
    val category: MissionCategory,
    val title: LocalizedText,
    val description: LocalizedText,
    val targetValue: Int,
    val rewardCoins: Int,
    val rewardXp: Int,
    val rewardSkinId: String? = null
)

data class CharacterProgress(
    val characterId: String,
    val level: Int = 1,
    val xp: Int = 0,
    val selectedSkinId: String = "${characterId}_classic"
)

data class ControlSettings(
    val buttonScale: Float = 1.0f,
    val joystickSize: Float = 1.0f,
    val joystickOffsetX: Float = 0f,
    val joystickOffsetY: Float = 0f,
    val actionPadOffsetX: Float = 0f,
    val actionPadOffsetY: Float = 0f,
    val sensitivity: Float = 1.0f
)

data class AudioSettings(
    val masterVolume: Float = 0.85f,
    val musicVolume: Float = 0.65f,
    val sfxVolume: Float = 0.9f,
    val voiceVolume: Float = 0.85f,
    val muted: Boolean = false
)

data class SettingsData(
    val language: AppLanguage = AppLanguage.UZ,
    val graphics: GraphicsQuality = GraphicsQuality.HIGH,
    val targetFps: TargetFps = TargetFps.FPS_60,
    val autoSave: Boolean = true,
    val audio: AudioSettings = AudioSettings(),
    val controls: ControlSettings = ControlSettings()
)

data class PlayerSaveData(
    val saveVersion: Int = 2,
    val playerName: String = "Shinobi",
    val introCompleted: Boolean = false,
    val selectedCharacterId: String = "naruto",
    val coins: Int = 600,
    val totalWins: Int = 0,
    val totalLosses: Int = 0,
    val totalBattles: Int = 0,
    val highestRankCleared: Int = 0,
    val unlockedCharacterIds: Set<String> = emptySet(),
    val unlockedSkinIds: Set<String> = emptySet(),
    val purchasedWeaponIds: Set<String> = setOf("shuriken_basic"),
    val equippedWeaponId: String = "shuriken_basic",
    val characterProgress: Map<String, CharacterProgress> = emptyMap(),
    val missionProgress: Map<String, Int> = emptyMap(),
    val claimedMissionIds: Set<String> = emptySet(),
    val lastDailyResetDay: Long = 0L,
    val settings: SettingsData = SettingsData()
)

data class BattleConfig(
    val mode: BattleMode,
    val playerCharacterId: String,
    val opponentCharacterIds: List<String>,
    val allyCharacterIds: List<String> = emptyList(),
    val arenaId: ArenaId,
    val aiDifficulty: AiDifficulty = AiDifficulty.CHUNIN,
    val rankStageNumber: Int = 0,
    val isLanHost: Boolean = false,
    val lanFormat: LanFormat = LanFormat.ONE_V_ONE
)

enum class LanFormat(val teamSize: Int, val label: String) {
    ONE_V_ONE(1, "1v1"),
    TWO_V_TWO(2, "2v2"),
    THREE_V_THREE(3, "3v3"),
    FOUR_V_FOUR(4, "4v4")
}

data class BattleResultData(
    val victory: Boolean,
    val mode: BattleMode,
    val playerCharacterId: String,
    val opponentCharacterId: String,
    val durationSec: Int,
    val maxCombo: Int,
    val damageDealt: Int,
    val jutsusUsed: Int,
    val substitutionsUsed: Int,
    val awakened: Boolean,
    val xpGained: Int,
    val coinsEarned: Int,
    val oldLevel: Int,
    val newLevel: Int,
    val newlyUnlockedJutsus: List<JutsuDef>,
    val newlyUnlockedCharacter: ShinobiDef?,
    val rankStageNumber: Int = 0
)

enum class AppScreen {
    STORY_INTRO,
    STARTER_SELECT,
    KONOHA_HUB,
    RANK_MODE,
    CLASSIC_MODE,
    TRAINING_MODE,
    LAN_MULTIPLAYER,
    SHOP,
    MISSIONS,
    PROFILE,
    SETTINGS,
    BATTLE_ARENA,
    BATTLE_RESULTS
}
