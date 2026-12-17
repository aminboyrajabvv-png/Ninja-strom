package com.example.game.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.game.audio.BgmMode
import com.example.game.audio.SfxType
import com.example.game.audio.ShinobiAudioEngine
import com.example.game.combat.CombatHudSnapshot
import com.example.game.combat.CombatSimulation
import com.example.game.data.ShinobiCatalog
import com.example.game.model.*
import com.example.game.network.LanLobbyState
import com.example.game.network.LanMultiplayerManager
import com.example.game.storage.SaveRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val saveRepo = SaveRepository(application)
    val audio = ShinobiAudioEngine()
    val lanManager = LanMultiplayerManager(application)

    private val _save = MutableStateFlow(saveRepo.load())
    val save: StateFlow<PlayerSaveData> = _save.asStateFlow()

    private val _screen = MutableStateFlow(
        if (_save.value.introCompleted) AppScreen.KONOHA_HUB else AppScreen.STORY_INTRO
    )
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _activeBattleConfig = MutableStateFlow<BattleConfig?>(null)
    val activeBattleConfig: StateFlow<BattleConfig?> = _activeBattleConfig.asStateFlow()

    private val _combatHud = MutableStateFlow(CombatHudSnapshot())
    val combatHud: StateFlow<CombatHudSnapshot> = _combatHud.asStateFlow()

    private val _battleResult = MutableStateFlow<BattleResultData?>(null)
    val battleResult: StateFlow<BattleResultData?> = _battleResult.asStateFlow()

    val lanState: StateFlow<LanLobbyState> = lanManager.state

    var currentCombatSim: CombatSimulation? = null
        private set

    init {
        audio.updateSettings(_save.value.settings.audio)
        syncBgmForScreen(_screen.value)
        lanManager.setOnStartMatchCallback { lobby ->
            val myPlayer = lobby.players.find { it.playerId == (if (lobby.isHost) "host" else lobby.players.lastOrNull()?.playerId) }
                ?: lobby.players.firstOrNull()
            val myChar = myPlayer?.characterId ?: _save.value.selectedCharacterId
            val myTeam = myPlayer?.team ?: 1
            val enemies = lobby.players.filter { it.team != myTeam }.map { it.characterId }
                .ifEmpty { listOf("sasuke") }
            val allies = lobby.players.filter { it.team == myTeam && it.playerId != myPlayer?.playerId }
                .map { it.characterId }
            startBattle(
                BattleConfig(
                    mode = BattleMode.LAN_MULTIPLAYER,
                    playerCharacterId = myChar,
                    opponentCharacterIds = enemies,
                    allyCharacterIds = allies,
                    arenaId = lobby.arenaId,
                    isLanHost = lobby.isHost,
                    lanFormat = lobby.format
                )
            )
        }
    }

    fun navigate(target: AppScreen) {
        audio.playSfx(SfxType.MENU_CLICK)
        _screen.value = target
        syncBgmForScreen(target)
    }

    fun navigateBackToHub() {
        audio.playSfx(SfxType.MENU_CLICK)
        currentCombatSim = null
        lanManager.attachCombatSimulation(null)
        _screen.value = AppScreen.KONOHA_HUB
        syncBgmForScreen(AppScreen.KONOHA_HUB)
    }

    private fun syncBgmForScreen(scr: AppScreen) {
        val bgm = when (scr) {
            AppScreen.STORY_INTRO, AppScreen.STARTER_SELECT -> BgmMode.CINEMATIC
            AppScreen.KONOHA_HUB -> BgmMode.KONOHA
            AppScreen.BATTLE_ARENA -> BgmMode.BATTLE
            else -> BgmMode.MENU
        }
        audio.setBgmMode(bgm)
    }

    fun completeStarterSelection(starterId: String) {
        val cur = _save.value
        val updatedUnlocked = cur.unlockedCharacterIds + starterId
        updateSave(
            cur.copy(
                introCompleted = true,
                selectedCharacterId = starterId,
                unlockedCharacterIds = updatedUnlocked
            )
        )
        navigate(AppScreen.KONOHA_HUB)
    }

    fun replayStoryIntro() {
        navigate(AppScreen.STORY_INTRO)
    }

    fun selectCharacter(charId: String) {
        if (charId !in _save.value.unlockedCharacterIds) return
        audio.playSfx(SfxType.MENU_CLICK)
        updateSave(_save.value.copy(selectedCharacterId = charId))
    }

    fun updatePlayerName(name: String) {
        val clean = name.trim().take(18).ifBlank { "Shinobi" }
        updateSave(_save.value.copy(playerName = clean))
    }

    fun startBattle(config: BattleConfig) {
        val cur = _save.value
        val pProg = cur.characterProgress[config.playerCharacterId] ?: CharacterProgress(config.playerCharacterId)
        val shinobi = ShinobiCatalog.getShinobi(config.playerCharacterId)
        val skin = shinobi.skins.find { it.id == pProg.selectedSkinId } ?: shinobi.skins.first()
        val weapon = ShinobiCatalog.getWeapon(cur.equippedWeaponId)

        val sim = CombatSimulation(
            config = config,
            playerLevel = pProg.level,
            playerSkin = skin,
            playerWeapon = weapon,
            graphics = cur.settings.graphics,
            audio = audio,
            onBattleFinish = { rawResult -> onCombatEnded(rawResult) }
        )
        currentCombatSim = sim
        lanManager.attachCombatSimulation(if (config.mode == BattleMode.LAN_MULTIPLAYER) sim else null)
        _activeBattleConfig.value = config
        _combatHud.value = sim.snapshot()
        _screen.value = AppScreen.BATTLE_ARENA
        syncBgmForScreen(AppScreen.BATTLE_ARENA)
    }

    fun updateHudSnapshot(snapshot: CombatHudSnapshot) {
        _combatHud.value = snapshot
    }

    fun exitBattleEarly() {
        currentCombatSim?.forceExitResult()
        if (currentCombatSim == null) navigateBackToHub()
    }

    private fun onCombatEnded(raw: BattleResultData) {
        val cur = _save.value
        val prevProg = cur.characterProgress[raw.playerCharacterId] ?: CharacterProgress(raw.playerCharacterId)
        val shinobi = ShinobiCatalog.getShinobi(raw.playerCharacterId)
        val (newLvl, newXp) = SaveRepository.applyXp(prevProg.level, prevProg.xp, raw.xpGained)

        val newlyUnlockedJutsus = shinobi.jutsus.filter { it.unlockLevel > prevProg.level && it.unlockLevel <= newLvl }

        val updatedProgress = cur.characterProgress.toMutableMap()
        updatedProgress[raw.playerCharacterId] = prevProg.copy(level = newLvl, xp = newXp)

        var newHighestRank = cur.highestRankCleared
        val unlockedChars = cur.unlockedCharacterIds.toMutableSet()
        var newlyUnlockedChar: ShinobiDef? = null

        if (raw.victory && raw.mode == BattleMode.RANK && raw.rankStageNumber > cur.highestRankCleared) {
            newHighestRank = raw.rankStageNumber
            ShinobiCatalog.allShinobi.forEach { s ->
                if (s.unlockRankStage in 1..newHighestRank && s.id !in unlockedChars) {
                    unlockedChars += s.id
                    newlyUnlockedChar = s
                }
            }
        }

        // Update mission & achievement counters
        val mp = cur.missionProgress.toMutableMap()
        fun addMission(id: String, inc: Int) { mp[id] = (mp[id] ?: 0) + inc }
        fun maxMission(id: String, v: Int) { mp[id] = maxOf(mp[id] ?: 0, v) }

        addMission("daily_battles_3", 1)
        if (raw.victory) {
            addMission("daily_wins_2", 1)
            addMission("ach_wins_10", 1)
        }
        addMission("daily_jutsu_5", raw.jutsusUsed)
        maxMission("combat_combo_10", raw.maxCombo)
        if (raw.mode == BattleMode.TRAINING) addMission("training_1", 1)
        maxMission("rank_5", newHighestRank)
        maxMission("rank_10", newHighestRank)
        if (raw.awakened) addMission("ach_awaken_3", 1)

        val updatedSave = cur.copy(
            coins = cur.coins + raw.coinsEarned,
            totalWins = cur.totalWins + if (raw.victory) 1 else 0,
            totalLosses = cur.totalLosses + if (!raw.victory) 1 else 0,
            totalBattles = cur.totalBattles + 1,
            highestRankCleared = newHighestRank,
            unlockedCharacterIds = unlockedChars,
            characterProgress = updatedProgress,
            missionProgress = mp
        )
        updateSave(updatedSave)

        _battleResult.value = raw.copy(
            oldLevel = prevProg.level,
            newLevel = newLvl,
            newlyUnlockedJutsus = newlyUnlockedJutsus,
            newlyUnlockedCharacter = newlyUnlockedChar
        )
        lanManager.attachCombatSimulation(null)
        currentCombatSim = null
        _screen.value = AppScreen.BATTLE_RESULTS
        audio.setBgmMode(BgmMode.MENU)
    }

    fun buyOrEquipWeapon(weapon: WeaponDef): Boolean {
        val cur = _save.value
        val charLvl = cur.characterProgress[cur.selectedCharacterId]?.level ?: 1
        if (weapon.id in cur.purchasedWeaponIds) {
            audio.playSfx(SfxType.MENU_CLICK)
            updateSave(cur.copy(equippedWeaponId = weapon.id))
            return true
        }
        if (cur.coins < weapon.costCoins || charLvl < weapon.unlockLevel) return false
        audio.playSfx(SfxType.VICTORY_FANFARE)
        updateSave(
            cur.copy(
                coins = cur.coins - weapon.costCoins,
                purchasedWeaponIds = cur.purchasedWeaponIds + weapon.id,
                equippedWeaponId = weapon.id
            )
        )
        return true
    }

    fun buyOrEquipSkin(skin: SkinDef): Boolean {
        val cur = _save.value
        val charProg = cur.characterProgress[skin.characterId] ?: CharacterProgress(skin.characterId)
        val map = cur.characterProgress.toMutableMap()

        if (skin.id in cur.unlockedSkinIds || skin.costCoins == 0) {
            audio.playSfx(SfxType.MENU_CLICK)
            map[skin.characterId] = charProg.copy(selectedSkinId = skin.id)
            updateSave(cur.copy(characterProgress = map, unlockedSkinIds = cur.unlockedSkinIds + skin.id))
            return true
        }
        if (cur.coins < skin.costCoins) return false
        audio.playSfx(SfxType.VICTORY_FANFARE)
        map[skin.characterId] = charProg.copy(selectedSkinId = skin.id)
        updateSave(
            cur.copy(
                coins = cur.coins - skin.costCoins,
                unlockedSkinIds = cur.unlockedSkinIds + skin.id,
                characterProgress = map
            )
        )
        return true
    }

    fun unlockShinobiWithCoins(shinobi: ShinobiDef): Boolean {
        val cur = _save.value
        if (shinobi.id in cur.unlockedCharacterIds) {
            selectCharacter(shinobi.id)
            return true
        }
        if (cur.coins < shinobi.unlockCoins) return false
        audio.playSfx(SfxType.VICTORY_FANFARE)
        updateSave(
            cur.copy(
                coins = cur.coins - shinobi.unlockCoins,
                unlockedCharacterIds = cur.unlockedCharacterIds + shinobi.id,
                selectedCharacterId = shinobi.id
            )
        )
        return true
    }

    fun claimMissionReward(mission: MissionDef) {
        val cur = _save.value
        if (mission.id in cur.claimedMissionIds) return
        val progress = cur.missionProgress[mission.id] ?: 0
        if (progress < mission.targetValue) return

        val charId = cur.selectedCharacterId
        val prevProg = cur.characterProgress[charId] ?: CharacterProgress(charId)
        val (newLvl, newXp) = SaveRepository.applyXp(prevProg.level, prevProg.xp, mission.rewardXp)
        val map = cur.characterProgress.toMutableMap()
        map[charId] = prevProg.copy(level = newLvl, xp = newXp)

        audio.playSfx(SfxType.VICTORY_FANFARE)
        updateSave(
            cur.copy(
                coins = cur.coins + mission.rewardCoins,
                claimedMissionIds = cur.claimedMissionIds + mission.id,
                characterProgress = map
            )
        )
    }

    fun updateSettings(transform: (SettingsData) -> SettingsData) {
        val cur = _save.value
        val next = transform(cur.settings)
        audio.updateSettings(next.audio)
        updateSave(cur.copy(settings = next))
    }

    fun resetSettings() {
        updateSettings { SettingsData(language = it.language) }
    }

    fun exportSaveBackup(): String = saveRepo.exportBackupJson(_save.value)

    fun importSaveBackup(json: String): Boolean {
        val restored = saveRepo.importBackupJson(json) ?: return false
        _save.value = restored
        audio.updateSettings(restored.settings.audio)
        return true
    }

    private fun updateSave(data: PlayerSaveData) {
        _save.value = data
        if (data.settings.autoSave) {
            saveRepo.save(data)
        }
    }

    override fun onCleared() {
        saveRepo.save(_save.value)
        lanManager.release()
        audio.release()
        super.onCleared()
    }
}
