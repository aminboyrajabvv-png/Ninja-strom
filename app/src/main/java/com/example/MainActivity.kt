package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.data.ShinobiCatalog
import com.example.game.model.AppScreen
import com.example.game.model.BattleConfig
import com.example.game.model.BattleMode
import com.example.game.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.game.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val save by vm.save.collectAsStateWithLifecycle()
                val screen by vm.screen.collectAsStateWithLifecycle()
                val battleConfig by vm.activeBattleConfig.collectAsStateWithLifecycle()
                val combatHud by vm.combatHud.collectAsStateWithLifecycle()
                val battleResult by vm.battleResult.collectAsStateWithLifecycle()
                val lanState by vm.lanState.collectAsStateWithLifecycle()

                when (screen) {
                    AppScreen.STORY_INTRO -> StoryIntroScreen(
                        language = save.settings.language,
                        graphics = save.settings.graphics,
                        onSelectLanguage = { lang -> vm.updateSettings { it.copy(language = lang) } },
                        onFinishIntro = { vm.navigate(AppScreen.STARTER_SELECT) }
                    )

                    AppScreen.STARTER_SELECT -> StarterSelectScreen(
                        language = save.settings.language,
                        graphics = save.settings.graphics,
                        onConfirmStarter = { starterId -> vm.completeStarterSelection(starterId) },
                        onBack = { vm.navigate(AppScreen.STORY_INTRO) }
                    )

                    AppScreen.KONOHA_HUB -> KonohaHubScreen(
                        save = save,
                        onNavigate = { vm.navigate(it) }
                    )

                    AppScreen.RANK_MODE -> RankModeScreen(
                        save = save,
                        onStartBattle = { cfg -> vm.startBattle(cfg) },
                        onBack = { vm.navigateBackToHub() }
                    )

                    AppScreen.CLASSIC_MODE -> ClassicModeScreen(
                        save = save,
                        isTraining = false,
                        onStartBattle = { cfg -> vm.startBattle(cfg) },
                        onBack = { vm.navigateBackToHub() }
                    )

                    AppScreen.TRAINING_MODE -> ClassicModeScreen(
                        save = save,
                        isTraining = true,
                        onStartBattle = { cfg -> vm.startBattle(cfg) },
                        onBack = { vm.navigateBackToHub() }
                    )

                    AppScreen.LAN_MULTIPLAYER -> LanMultiplayerScreen(
                        save = save,
                        lobby = lanState,
                        lanManager = vm.lanManager,
                        onBack = { vm.navigateBackToHub() }
                    )

                    AppScreen.SHOP -> ShopScreen(
                        save = save,
                        onBuyOrEquipWeapon = { vm.buyOrEquipWeapon(it) },
                        onBuyOrEquipSkin = { vm.buyOrEquipSkin(it) },
                        onUnlockOrSelectShinobi = { vm.unlockShinobiWithCoins(it) },
                        onBack = { vm.navigateBackToHub() }
                    )

                    AppScreen.MISSIONS -> MissionsScreen(
                        save = save,
                        onClaimMission = { vm.claimMissionReward(it) },
                        onBack = { vm.navigateBackToHub() }
                    )

                    AppScreen.PROFILE -> ProfileScreen(
                        save = save,
                        onUpdateName = { vm.updatePlayerName(it) },
                        onSelectCharacter = { vm.selectCharacter(it) },
                        onBack = { vm.navigateBackToHub() }
                    )

                    AppScreen.SETTINGS -> SettingsScreen(
                        save = save,
                        onUpdateSettings = { vm.updateSettings(it) },
                        onResetSettings = { vm.resetSettings() },
                        onExportBackup = { vm.exportSaveBackup() },
                        onImportBackup = { vm.importSaveBackup(it) },
                        onReplayIntro = { vm.replayStoryIntro() },
                        onBack = { vm.navigateBackToHub() }
                    )

                    AppScreen.BATTLE_ARENA -> {
                        val sim = vm.currentCombatSim
                        val cfg = battleConfig
                        if (sim != null && cfg != null) {
                            BattleArenaScreen(
                                config = cfg,
                                sim = sim,
                                hud = combatHud,
                                settings = save.settings,
                                lanLatencyMs = lanState.latencyMs,
                                onHudUpdate = { vm.updateHudSnapshot(it) },
                                onExitBattle = { vm.exitBattleEarly() }
                            )
                        } else {
                            vm.navigateBackToHub()
                        }
                    }

                    AppScreen.BATTLE_RESULTS -> {
                        val res = battleResult
                        if (res != null) {
                            BattleResultsScreen(
                                result = res,
                                save = save,
                                onRetry = {
                                    battleConfig?.let { vm.startBattle(it) } ?: vm.navigateBackToHub()
                                },
                                onNextRankStage = { nextStage ->
                                    val st = ShinobiCatalog.rankStages.find { it.stage == nextStage }
                                    if (st != null) {
                                        vm.startBattle(
                                            BattleConfig(
                                                mode = BattleMode.RANK,
                                                playerCharacterId = save.selectedCharacterId,
                                                opponentCharacterIds = listOf(st.opponentId),
                                                arenaId = st.arenaId,
                                                aiDifficulty = st.aiDifficulty,
                                                rankStageNumber = st.stage
                                            )
                                        )
                                    } else {
                                        vm.navigateBackToHub()
                                    }
                                },
                                onReturnHub = { vm.navigateBackToHub() }
                            )
                        } else {
                            vm.navigateBackToHub()
                        }
                    }
                }
            }
        }
    }
}
