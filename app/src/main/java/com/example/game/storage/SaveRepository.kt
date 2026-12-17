package com.example.game.storage

import android.content.Context
import com.example.game.data.ShinobiCatalog
import com.example.game.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.math.pow

class SaveRepository(private val context: Context) {

    private val primaryFile: File get() = File(context.filesDir, "shinobi_save_v2.json")
    private val backupFile: File get() = File(context.filesDir, "shinobi_save_v2_backup.json")

    companion object {
        const val CURRENT_SAVE_VERSION = 2
        const val MAX_LEVEL = 100

        /**
         * Balanced Storm-inspired exponential progression curve up to Level 100.
         * Lv1->2 = 120 XP, scaling smoothly so Lv100 takes sustained Rank & Classic play.
         */
        fun xpForNextLevel(level: Int): Int {
            if (level >= MAX_LEVEL) return 0
            return (110 + (level.toDouble().pow(1.68) * 32.0)).toInt()
        }

        fun applyXp(currentLevel: Int, currentXp: Int, gainedXp: Int): Pair<Int, Int> {
            var lvl = currentLevel.coerceIn(1, MAX_LEVEL)
            var xp = (currentXp + gainedXp).coerceAtLeast(0)
            while (lvl < MAX_LEVEL) {
                val needed = xpForNextLevel(lvl)
                if (xp >= needed) {
                    xp -= needed
                    lvl++
                } else {
                    break
                }
            }
            if (lvl >= MAX_LEVEL) xp = 0
            return lvl to xp
        }
    }

    fun load(): PlayerSaveData {
        val loaded = tryParseFile(primaryFile) ?: tryParseFile(backupFile)
        val base = loaded ?: createDefaultSave()
        return checkDailyReset(base)
    }

    fun save(data: PlayerSaveData) {
        val json = toJson(data).toString(2)
        runCatching {
            if (primaryFile.exists()) {
                primaryFile.copyTo(backupFile, overwrite = true)
            }
            primaryFile.writeText(json)
        }
    }

    fun exportBackupJson(data: PlayerSaveData): String = toJson(data).toString()

    fun importBackupJson(rawJson: String): PlayerSaveData? {
        return runCatching {
            val obj = JSONObject(rawJson)
            fromJson(obj)
        }.getOrNull()?.also { save(it) }
    }

    private fun tryParseFile(file: File): PlayerSaveData? {
        if (!file.exists()) return null
        return runCatching {
            val text = file.readText()
            if (text.isBlank()) return null
            fromJson(JSONObject(text))
        }.getOrNull()
    }

    private fun checkDailyReset(data: PlayerSaveData): PlayerSaveData {
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        if (data.lastDailyResetDay == today) return data
        val dailyIds = ShinobiCatalog.missions
            .filter { it.category == MissionCategory.DAILY }
            .map { it.id }
            .toSet()
        val updatedProgress = data.missionProgress.toMutableMap()
        dailyIds.forEach { updatedProgress[it] = 0 }
        val updatedClaimed = data.claimedMissionIds - dailyIds
        return data.copy(
            missionProgress = updatedProgress,
            claimedMissionIds = updatedClaimed,
            lastDailyResetDay = today
        )
    }

    private fun createDefaultSave(): PlayerSaveData {
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val defaultUnlocked = ShinobiCatalog.starterShinobi.map { it.id }.toSet()
        val defaultSkins = ShinobiCatalog.allShinobi.map { "${it.id}_classic" }.toSet()
        val progress = ShinobiCatalog.allShinobi.associate {
            it.id to CharacterProgress(characterId = it.id, level = 1, xp = 0, selectedSkinId = "${it.id}_classic")
        }
        return PlayerSaveData(
            saveVersion = CURRENT_SAVE_VERSION,
            playerName = "Shinobi",
            introCompleted = false,
            selectedCharacterId = "naruto",
            coins = 600,
            unlockedCharacterIds = defaultUnlocked,
            unlockedSkinIds = defaultSkins,
            purchasedWeaponIds = setOf("shuriken_basic"),
            equippedWeaponId = "shuriken_basic",
            characterProgress = progress,
            lastDailyResetDay = today
        )
    }

    private fun toJson(d: PlayerSaveData): JSONObject {
        val obj = JSONObject()
        obj.put("saveVersion", d.saveVersion)
        obj.put("playerName", d.playerName)
        obj.put("introCompleted", d.introCompleted)
        obj.put("selectedCharacterId", d.selectedCharacterId)
        obj.put("coins", d.coins)
        obj.put("totalWins", d.totalWins)
        obj.put("totalLosses", d.totalLosses)
        obj.put("totalBattles", d.totalBattles)
        obj.put("highestRankCleared", d.highestRankCleared)
        obj.put("unlockedCharacterIds", JSONArray(d.unlockedCharacterIds.toList()))
        obj.put("unlockedSkinIds", JSONArray(d.unlockedSkinIds.toList()))
        obj.put("purchasedWeaponIds", JSONArray(d.purchasedWeaponIds.toList()))
        obj.put("equippedWeaponId", d.equippedWeaponId)
        obj.put("claimedMissionIds", JSONArray(d.claimedMissionIds.toList()))
        obj.put("lastDailyResetDay", d.lastDailyResetDay)

        val cpObj = JSONObject()
        d.characterProgress.forEach { (id, cp) ->
            cpObj.put(id, JSONObject().apply {
                put("level", cp.level)
                put("xp", cp.xp)
                put("selectedSkinId", cp.selectedSkinId)
            })
        }
        obj.put("characterProgress", cpObj)

        val mpObj = JSONObject()
        d.missionProgress.forEach { (id, v) -> mpObj.put(id, v) }
        obj.put("missionProgress", mpObj)

        val s = d.settings
        obj.put("settings", JSONObject().apply {
            put("language", s.language.name)
            put("graphics", s.graphics.name)
            put("targetFps", s.targetFps.name)
            put("autoSave", s.autoSave)
            put("audio", JSONObject().apply {
                put("masterVolume", s.audio.masterVolume.toDouble())
                put("musicVolume", s.audio.musicVolume.toDouble())
                put("sfxVolume", s.audio.sfxVolume.toDouble())
                put("voiceVolume", s.audio.voiceVolume.toDouble())
                put("muted", s.audio.muted)
            })
            put("controls", JSONObject().apply {
                put("buttonScale", s.controls.buttonScale.toDouble())
                put("joystickSize", s.controls.joystickSize.toDouble())
                put("joystickOffsetX", s.controls.joystickOffsetX.toDouble())
                put("joystickOffsetY", s.controls.joystickOffsetY.toDouble())
                put("actionPadOffsetX", s.controls.actionPadOffsetX.toDouble())
                put("actionPadOffsetY", s.controls.actionPadOffsetY.toDouble())
                put("sensitivity", s.controls.sensitivity.toDouble())
            })
        })
        return obj
    }

    private fun fromJson(obj: JSONObject): PlayerSaveData {
        val default = createDefaultSave()
        fun jsonArrayToSet(key: String, fallback: Set<String>): Set<String> {
            val arr = obj.optJSONArray(key) ?: return fallback
            val out = mutableSetOf<String>()
            for (i in 0 until arr.length()) out.add(arr.optString(i))
            return out.ifEmpty { fallback }
        }

        val cpMap = default.characterProgress.toMutableMap()
        obj.optJSONObject("characterProgress")?.let { cpObj ->
            cpObj.keys().forEach { id ->
                val item = cpObj.optJSONObject(id)
                if (item != null) {
                    cpMap[id] = CharacterProgress(
                        characterId = id,
                        level = item.optInt("level", 1).coerceIn(1, MAX_LEVEL),
                        xp = item.optInt("xp", 0).coerceAtLeast(0),
                        selectedSkinId = item.optString("selectedSkinId", "${id}_classic")
                    )
                }
            }
        }

        val mpMap = mutableMapOf<String, Int>()
        obj.optJSONObject("missionProgress")?.let { mpObj ->
            mpObj.keys().forEach { k -> mpMap[k] = mpObj.optInt(k, 0) }
        }

        val sObj = obj.optJSONObject("settings")
        val aObj = sObj?.optJSONObject("audio")
        val cObj = sObj?.optJSONObject("controls")

        val settings = SettingsData(
            language = runCatching { AppLanguage.valueOf(sObj?.optString("language") ?: "UZ") }.getOrDefault(AppLanguage.UZ),
            graphics = runCatching { GraphicsQuality.valueOf(sObj?.optString("graphics") ?: "HIGH") }.getOrDefault(GraphicsQuality.HIGH),
            targetFps = runCatching { TargetFps.valueOf(sObj?.optString("targetFps") ?: "FPS_60") }.getOrDefault(TargetFps.FPS_60),
            autoSave = sObj?.optBoolean("autoSave", true) ?: true,
            audio = AudioSettings(
                masterVolume = aObj?.optDouble("masterVolume", 0.85)?.toFloat() ?: 0.85f,
                musicVolume = aObj?.optDouble("musicVolume", 0.65)?.toFloat() ?: 0.65f,
                sfxVolume = aObj?.optDouble("sfxVolume", 0.90)?.toFloat() ?: 0.90f,
                voiceVolume = aObj?.optDouble("voiceVolume", 0.85)?.toFloat() ?: 0.85f,
                muted = aObj?.optBoolean("muted", false) ?: false
            ),
            controls = ControlSettings(
                buttonScale = cObj?.optDouble("buttonScale", 1.0)?.toFloat() ?: 1.0f,
                joystickSize = cObj?.optDouble("joystickSize", 1.0)?.toFloat() ?: 1.0f,
                joystickOffsetX = cObj?.optDouble("joystickOffsetX", 0.0)?.toFloat() ?: 0f,
                joystickOffsetY = cObj?.optDouble("joystickOffsetY", 0.0)?.toFloat() ?: 0f,
                actionPadOffsetX = cObj?.optDouble("actionPadOffsetX", 0.0)?.toFloat() ?: 0f,
                actionPadOffsetY = cObj?.optDouble("actionPadOffsetY", 0.0)?.toFloat() ?: 0f,
                sensitivity = cObj?.optDouble("sensitivity", 1.0)?.toFloat() ?: 1.0f
            )
        )

        return PlayerSaveData(
            saveVersion = obj.optInt("saveVersion", CURRENT_SAVE_VERSION),
            playerName = obj.optString("playerName", "Shinobi").ifBlank { "Shinobi" },
            introCompleted = obj.optBoolean("introCompleted", false),
            selectedCharacterId = obj.optString("selectedCharacterId", "naruto"),
            coins = obj.optInt("coins", 600).coerceAtLeast(0),
            totalWins = obj.optInt("totalWins", 0).coerceAtLeast(0),
            totalLosses = obj.optInt("totalLosses", 0).coerceAtLeast(0),
            totalBattles = obj.optInt("totalBattles", 0).coerceAtLeast(0),
            highestRankCleared = obj.optInt("highestRankCleared", 0).coerceIn(0, 15),
            unlockedCharacterIds = jsonArrayToSet("unlockedCharacterIds", default.unlockedCharacterIds),
            unlockedSkinIds = jsonArrayToSet("unlockedSkinIds", default.unlockedSkinIds),
            purchasedWeaponIds = jsonArrayToSet("purchasedWeaponIds", default.purchasedWeaponIds),
            equippedWeaponId = obj.optString("equippedWeaponId", "shuriken_basic"),
            characterProgress = cpMap,
            missionProgress = mpMap,
            claimedMissionIds = jsonArrayToSet("claimedMissionIds", emptySet()),
            lastDailyResetDay = obj.optLong("lastDailyResetDay", default.lastDailyResetDay),
            settings = settings
        )
    }
}
