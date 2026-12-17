package com.example.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.game.combat.CombatHudSnapshot
import com.example.game.combat.CombatSimulation
import com.example.game.data.ShinobiCatalog
import com.example.game.engine3d.GameGLRenderer
import com.example.game.engine3d.GameGLSurfaceView
import com.example.game.engine3d.Scene3DMode
import com.example.game.i18n.Strings
import com.example.game.model.*
import com.example.game.storage.SaveRepository
import com.example.game.ui.components.CombatActionButton
import com.example.game.ui.components.VirtualJoystick
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun BattleArenaScreen(
    config: BattleConfig,
    sim: CombatSimulation,
    hud: CombatHudSnapshot,
    settings: SettingsData,
    lanLatencyMs: Int,
    onHudUpdate: (CombatHudSnapshot) -> Unit,
    onExitBattle: () -> Unit
) {
    var paused by remember { mutableStateOf(false) }
    var selectedJutsuSlot by remember { mutableIntStateOf(0) }
    var dummyBehavior by remember { mutableStateOf(TrainingDummyBehavior.PASSIVE) }
    var infiniteRes by remember { mutableStateOf(config.mode == BattleMode.TRAINING) }

    BackHandler { paused = !paused }

    val lang = settings.language
    val renderer = remember(sim) {
        GameGLRenderer(onHudSnapshot = onHudUpdate).apply {
            sceneMode = Scene3DMode.BATTLE
            currentBattleArenaId = config.arenaId
            graphicsQuality = settings.graphics
            targetFps = settings.targetFps
            combatSim = sim
        }
    }

    LaunchedEffect(settings.graphics, settings.targetFps) {
        renderer.graphicsQuality = settings.graphics
        renderer.targetFps = settings.targetFps
    }

    Box(modifier = Modifier.fillMaxSize().background(ShinobiBlack)) {
        AndroidView(
            factory = { ctx -> GameGLSurfaceView(ctx, renderer, allowOrbitDrag = false) },
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP COMBAT HUD: P1 HP/Chakra | Timer + Pause | P2 HP/Chakra
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Player 1 Gauge
                    FighterHudBar(
                        name = hud.p1Name,
                        hp = hud.p1Hp,
                        maxHp = hud.p1MaxHp,
                        chakra = hud.p1Chakra,
                        maxChakra = hud.p1MaxChakra,
                        awakening = hud.p1Awakening,
                        awakened = hud.p1Awakened,
                        alignRight = false,
                        modifier = Modifier.weight(1f)
                    )

                    // Center Timer & Pause Button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            color = ShinobiBlack.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ShinobiOrange)
                        ) {
                            Text(
                                text = "${hud.elapsedSec}s",
                                style = MaterialTheme.typography.titleLarge,
                                color = ShinobiWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (config.mode == BattleMode.LAN_MULTIPLAYER && lanLatencyMs > 0) {
                            Text("${lanLatencyMs}ms", style = MaterialTheme.typography.labelSmall, color = ChakraCyan)
                        }
                        IconButton(
                            onClick = { paused = true },
                            modifier = Modifier.testTag("battle_pause_button")
                        ) {
                            Icon(Icons.Filled.Pause, contentDescription = Strings.t("pause", lang), tint = ShinobiWhite)
                        }
                    }

                    // Opponent Gauge
                    FighterHudBar(
                        name = hud.p2Name,
                        hp = hud.p2Hp,
                        maxHp = hud.p2MaxHp,
                        chakra = hud.p2Chakra,
                        maxChakra = hud.p2MaxChakra,
                        awakening = 0f,
                        awakened = hud.p2Awakened,
                        alignRight = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Combo counter & Banner notifications
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (hud.p1Combo >= 2) {
                        Surface(
                            color = ShinobiOrange.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${hud.p1Combo} ${Strings.t("hud_combo", lang)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = ShinobiBlack,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }

                    if (hud.bannerMessage.isNotBlank()) {
                        Surface(
                            color = ShinobiBlack.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ShinobiGold)
                        ) {
                            Text(
                                text = hud.bannerMessage,
                                style = MaterialTheme.typography.labelLarge,
                                color = ShinobiGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Training Mode Controls & Checklist
                if (config.mode == BattleMode.TRAINING) {
                    Surface(
                        color = ShinobiBlack.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, KonohaLeafGreen.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TrainingDummyBehavior.entries.forEach { beh ->
                                    val labelKey = when (beh) {
                                        TrainingDummyBehavior.PASSIVE -> "training_passive"
                                        TrainingDummyBehavior.AUTO_GUARD -> "training_guard"
                                        TrainingDummyBehavior.COUNTER_ATTACK -> "training_counter"
                                        TrainingDummyBehavior.AGGRESSIVE_AI -> "training_ai"
                                    }
                                    FilterChip(
                                        selected = dummyBehavior == beh,
                                        onClick = {
                                            dummyBehavior = beh
                                            sim.dummyBehavior = beh
                                        },
                                        label = { Text(Strings.t(labelKey, lang), fontSize = 10.sp) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${Strings.t("training_checklist", lang)}: ${hud.practiceStepsCompleted.size}/6",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KonohaLeafGreen
                                )
                                FilterChip(
                                    selected = infiniteRes,
                                    onClick = {
                                        infiniteRes = !infiniteRes
                                        sim.infiniteResources = infiniteRes
                                    },
                                    label = { Text(Strings.t("training_refill", lang), fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                }
            }

            // BOTTOM VIRTUAL CONTROLS: Joystick (Left) + Naruto Storm Action Cluster (Right)
            val ctrl = settings.controls
            val btnSize = (54f * ctrl.buttonScale).dp.coerceAtLeast(48.dp)
            val smallBtn = (48f * ctrl.buttonScale).dp.coerceAtLeast(48.dp)

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                VirtualJoystick(
                    sizeDp = (118f * ctrl.joystickSize).dp,
                    sensitivity = ctrl.sensitivity,
                    modifier = Modifier.offset {
                        IntOffset(ctrl.joystickOffsetX.roundToInt(), ctrl.joystickOffsetY.roundToInt())
                    },
                    onMove = { x, z ->
                        sim.joyX = x
                        sim.joyZ = z
                    }
                )

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.offset {
                        IntOffset(ctrl.actionPadOffsetX.roundToInt(), ctrl.actionPadOffsetY.roundToInt())
                    }
                ) {
                    // Jutsu selector strip (cycles unlocked character jutsus)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        sim.unlockedPlayerJutsus.forEachIndexed { idx, j ->
                            val sel = selectedJutsuSlot == idx
                            FilterChip(
                                selected = sel,
                                onClick = { selectedJutsuSlot = idx },
                                label = {
                                    Text(
                                        text = j.name.get(lang).take(10),
                                        fontSize = 10.sp,
                                        maxLines = 1
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChakraCyan,
                                    selectedLabelColor = ShinobiBlack
                                )
                            )
                        }
                    }

                    // Row 1: Awaken (if ready) + Ultimate + Substitution + Chakra Charge
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (hud.p1Awakening >= 100f && !hud.p1Awakened) {
                            CombatActionButton(
                                label = Strings.t("btn_awaken", lang),
                                accentColor = ShinobiGold,
                                sizeDp = smallBtn,
                                testTag = "btn_awaken",
                                onClick = { sim.playerAwaken() }
                            )
                        }
                        CombatActionButton(
                            label = Strings.t("btn_ultimate", lang),
                            accentColor = CombatCrimson,
                            sizeDp = smallBtn,
                            cooldownSec = hud.p1UltimateCooldown,
                            enabled = hud.p1Chakra >= sim.player.shinobi.ultimateJutsu.chakraCost,
                            testTag = "btn_ultimate",
                            onClick = { sim.playerCastUltimate() }
                        )
                        CombatActionButton(
                            label = Strings.t("btn_sub", lang),
                            accentColor = ShinobiWhite,
                            sizeDp = smallBtn,
                            cooldownSec = hud.p1SubCooldown,
                            testTag = "btn_substitute",
                            onClick = { sim.playerSubstitute() }
                        )
                        CombatActionButton(
                            label = Strings.t("btn_chakra", lang),
                            accentColor = ChakraCyan,
                            sizeDp = smallBtn,
                            testTag = "btn_chakra",
                            onPressChanged = { held -> sim.chargeHeld = held }
                        )
                    }

                    // Row 2: Guard + Dash + Jutsu + Jump + Primary Attack
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        CombatActionButton(
                            label = Strings.t("btn_guard", lang),
                            accentColor = KonohaLeafGreen,
                            sizeDp = smallBtn,
                            testTag = "btn_guard",
                            onPressChanged = { held -> sim.guardHeld = held }
                        )
                        CombatActionButton(
                            label = Strings.t("btn_dash", lang),
                            accentColor = ShinobiOrangeBright,
                            sizeDp = smallBtn,
                            testTag = "btn_dash",
                            onClick = { sim.playerDash() }
                        )
                        val activeJutsu = sim.unlockedPlayerJutsus.getOrNull(selectedJutsuSlot) ?: sim.unlockedPlayerJutsus.firstOrNull()
                        val jutsuCd = hud.p1JutsuCooldowns.getOrElse(selectedJutsuSlot) { 0f }
                        CombatActionButton(
                            label = Strings.t("btn_jutsu", lang),
                            accentColor = ChakraCyan,
                            sizeDp = btnSize,
                            cooldownSec = jutsuCd,
                            enabled = activeJutsu != null && hud.p1Chakra >= activeJutsu.chakraCost,
                            testTag = "btn_jutsu",
                            onClick = { sim.playerCastJutsu(selectedJutsuSlot) }
                        )
                        CombatActionButton(
                            label = Strings.t("btn_jump", lang),
                            accentColor = ShinobiGold,
                            sizeDp = smallBtn,
                            testTag = "btn_jump",
                            onClick = { sim.playerJump() }
                        )
                        CombatActionButton(
                            label = Strings.t("btn_attack", lang),
                            accentColor = ShinobiOrange,
                            sizeDp = (btnSize + 8.dp),
                            testTag = "btn_attack",
                            onClick = { sim.playerAttack() }
                        )
                    }
                }
            }
        }

        // Ultimate Jutsu Cinematic Letterbox Overlay
        AnimatedVisibility(
            visible = hud.cinematicActive,
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ShinobiBlack.copy(alpha = 0.85f))
                    .border(2.dp, ShinobiGold)
                    .padding(vertical = 18.dp, horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = hud.cinematicTitle.uppercase(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = ShinobiGold
                )
            }
        }

        // Pause Modal
        if (paused) {
            Box(
                modifier = Modifier.fillMaxSize().background(ShinobiBlack.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = ShinobiNavySurface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ShinobiOrange),
                    modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth(0.84f)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(Strings.t("pause", lang), style = MaterialTheme.typography.headlineMedium, color = ShinobiOrange)
                        Button(
                            onClick = { paused = false },
                            colors = ButtonDefaults.buttonColors(containerColor = ShinobiOrange, contentColor = ShinobiBlack),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(Strings.t("resume", lang), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                paused = false
                                onExitBattle()
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(Strings.t("exit_battle", lang), color = CombatCrimson)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FighterHudBar(
    name: String,
    hp: Float,
    maxHp: Float,
    chakra: Float,
    maxChakra: Float,
    awakening: Float,
    awakened: Boolean,
    alignRight: Boolean,
    modifier: Modifier = Modifier
) {
    val hpFrac = (hp / maxHp.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val chFrac = (chakra / maxChakra.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val hpCol = when {
        hpFrac > 0.5f -> KonohaLeafGreen
        hpFrac > 0.25f -> ShinobiGold
        else -> CombatCrimson
    }

    Surface(
        color = ShinobiBlack.copy(alpha = 0.72f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (awakened) ShinobiGold else ShinobiBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = if (alignRight) Alignment.End else Alignment.Start
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge,
                color = if (awakened) ShinobiGold else ShinobiWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            LinearProgressIndicator(
                progress = { hpFrac },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = hpCol,
                trackColor = ShinobiNavyElevated
            )
            Spacer(Modifier.height(3.dp))
            LinearProgressIndicator(
                progress = { chFrac },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = ChakraCyan,
                trackColor = ShinobiNavyElevated
            )
            if (!alignRight && awakening > 0f) {
                Spacer(Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { (awakening / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(0.7f).height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = ShinobiGold,
                    trackColor = ShinobiNavyElevated
                )
            }
        }
    }
}

@Composable
fun BattleResultsScreen(
    result: BattleResultData,
    save: PlayerSaveData,
    onRetry: () -> Unit,
    onNextRankStage: (Int) -> Unit,
    onReturnHub: () -> Unit
) {
    BackHandler { onReturnHub() }
    val lang = save.settings.language
    val playerDef = ShinobiCatalog.getShinobi(result.playerCharacterId)
    val oppDef = ShinobiCatalog.getShinobi(result.opponentCharacterId)
    val prog = save.characterProgress[playerDef.id] ?: CharacterProgress(playerDef.id)
    val nextXp = SaveRepository.xpForNextLevel(prog.level).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(if (result.victory) ShinobiNavy else Color(0xFF280B12), ShinobiBlack)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (result.victory) Strings.t("victory", lang) else Strings.t("defeat", lang),
                style = MaterialTheme.typography.displayLarge,
                color = if (result.victory) ShinobiGold else CombatCrimson
            )
            Text(
                text = "${playerDef.name}  VS  ${oppDef.name}",
                style = MaterialTheme.typography.titleMedium,
                color = ShinobiWhite
            )
        }

        Surface(
            color = ShinobiNavySurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, ShinobiBorder),
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ResultStatRow(Strings.t("xp_gained", lang), "+${result.xpGained} XP", ChakraCyan)
                ResultStatRow(Strings.t("coins_earned", lang), "+${result.coinsEarned}", ShinobiGold)
                ResultStatRow(Strings.t("duration", lang), "${result.durationSec}s", ShinobiWhite)
                ResultStatRow(Strings.t("max_combo", lang), "${result.maxCombo}", ShinobiOrange)
                ResultStatRow(Strings.t("damage_dealt", lang), "${result.damageDealt}", ShinobiWhite)
                ResultStatRow(Strings.t("jutsus_used", lang), "${result.jutsusUsed}", ChakraCyan)

                HorizontalDivider(color = ShinobiBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${playerDef.name} Lv.${prog.level}", style = MaterialTheme.typography.titleMedium, color = ShinobiOrange)
                    Text("${prog.xp} / $nextXp XP", style = MaterialTheme.typography.bodyMedium, color = ShinobiMuted)
                }
                LinearProgressIndicator(
                    progress = { (prog.xp.toFloat() / nextXp).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = ChakraCyan,
                    trackColor = ShinobiNavyElevated
                )

                if (result.newLevel > result.oldLevel) {
                    Text(
                        text = "${Strings.t("level_up", lang)} (${result.oldLevel} -> ${result.newLevel})",
                        style = MaterialTheme.typography.titleMedium,
                        color = ShinobiGold
                    )
                }
                result.newlyUnlockedJutsus.forEach { j ->
                    Text(
                        text = "${Strings.t("new_jutsu_unlocked", lang)}: ${j.name.get(lang)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KonohaLeafGreen
                    )
                }
                result.newlyUnlockedCharacter?.let { unlocked ->
                    Text(
                        text = "${Strings.t("new_shinobi_unlocked", lang)}: ${unlocked.name}!",
                        style = MaterialTheme.typography.titleMedium,
                        color = ShinobiGold
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (result.victory && result.mode == BattleMode.RANK && result.rankStageNumber in 1 until ShinobiCatalog.rankStages.size) {
                Button(
                    onClick = { onNextRankStage(result.rankStageNumber + 1) },
                    colors = ButtonDefaults.buttonColors(containerColor = ShinobiGold, contentColor = ShinobiBlack),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("results_next_stage")
                ) {
                    Text(Strings.t("next_stage", lang), fontWeight = FontWeight.Bold)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onRetry,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("results_retry")
                ) {
                    Text(Strings.t("retry_battle", lang), color = ShinobiOrange)
                }
                Button(
                    onClick = onReturnHub,
                    colors = ButtonDefaults.buttonColors(containerColor = ShinobiOrange, contentColor = ShinobiBlack),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("results_return_hub")
                ) {
                    Text(Strings.t("return_hub", lang), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ResultStatRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = ShinobiMuted)
        Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor)
    }
}
