package com.example.game.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.data.ShinobiCatalog
import com.example.game.i18n.Strings
import com.example.game.model.*
import com.example.game.storage.SaveRepository
import com.example.game.ui.components.ShinobiPreview3DCard
import com.example.ui.theme.*

@Composable
fun ShopScreen(
    save: PlayerSaveData,
    onBuyOrEquipWeapon: (WeaponDef) -> Boolean,
    onBuyOrEquipSkin: (SkinDef) -> Boolean,
    onUnlockOrSelectShinobi: (ShinobiDef) -> Boolean,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = save.settings.language
    var tab by remember { mutableIntStateOf(0) }
    val selectedChar = ShinobiCatalog.getShinobi(save.selectedCharacterId)
    val charProg = save.characterProgress[selectedChar.id] ?: CharacterProgress(selectedChar.id)
    val activeSkin = selectedChar.skins.find { it.id == charProg.selectedSkinId } ?: selectedChar.skins.first()
    val equippedWeapon = ShinobiCatalog.getWeapon(save.equippedWeaponId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ShinobiNavy, ShinobiBlack)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                ScreenTopHeader(Strings.t("menu_shop", lang), onBack, lang)
            }
            Text("${save.coins} ${Strings.t("coins", lang)}", style = MaterialTheme.typography.titleMedium, color = ShinobiGold)
        }

        // Live 3D rotating model preview updating immediately when skin/weapon changes!
        ShinobiPreview3DCard(
            shinobi = selectedChar,
            skin = activeSkin,
            weapon = equippedWeapon,
            graphics = save.settings.graphics,
            modifier = Modifier.fillMaxWidth().height(175.dp)
        )

        Spacer(Modifier.height(10.dp))

        TabRow(selectedTabIndex = tab, containerColor = ShinobiNavySurface, contentColor = ShinobiOrange) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(Strings.t("shop_weapons", lang)) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(Strings.t("shop_skins", lang)) })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text(Strings.t("shop_shinobi", lang)) })
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            when (tab) {
                0 -> items(ShinobiCatalog.weapons, key = { it.id }) { w ->
                    val owned = w.id in save.purchasedWeaponIds
                    val eq = w.id == save.equippedWeaponId
                    val lvlOk = charProg.level >= w.unlockLevel
                    Surface(
                        color = ShinobiNavySurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (eq) ShinobiGold else ShinobiBorder)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(w.name.get(lang), style = MaterialTheme.typography.titleMedium, color = ShinobiWhite)
                                Text(w.description.get(lang), style = MaterialTheme.typography.bodyMedium, color = ChakraCyan)
                                Text("Req Lv.${w.unlockLevel} • ${w.costCoins} ${Strings.t("coins", lang)}", style = MaterialTheme.typography.labelSmall, color = ShinobiGold)
                            }
                            Button(
                                onClick = { onBuyOrEquipWeapon(w) },
                                enabled = !eq && (owned || (save.coins >= w.costCoins && lvlOk)),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    when {
                                        eq -> Strings.t("equipped", lang)
                                        owned -> Strings.t("equip", lang)
                                        else -> "${Strings.t("buy", lang)} ${w.costCoins}"
                                    }
                                )
                            }
                        }
                    }
                }
                1 -> items(selectedChar.skins, key = { it.id }) { sk ->
                    val owned = sk.id in save.unlockedSkinIds || sk.costCoins == 0
                    val eq = sk.id == activeSkin.id
                    Surface(
                        color = ShinobiNavySurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (eq) ShinobiOrange else ShinobiBorder)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${selectedChar.name}: ${sk.name.get(lang)}", style = MaterialTheme.typography.titleMedium, color = ShinobiWhite)
                                Text(sk.unlockCondition.get(lang), style = MaterialTheme.typography.bodyMedium, color = ShinobiMuted)
                            }
                            Button(
                                onClick = { onBuyOrEquipSkin(sk) },
                                enabled = !eq && (owned || save.coins >= sk.costCoins),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    when {
                                        eq -> Strings.t("equipped", lang)
                                        owned -> Strings.t("equip", lang)
                                        else -> "${Strings.t("buy", lang)} ${sk.costCoins}"
                                    }
                                )
                            }
                        }
                    }
                }
                else -> items(ShinobiCatalog.allShinobi, key = { it.id }) { sh ->
                    val unlocked = sh.id in save.unlockedCharacterIds
                    val isSel = sh.id == save.selectedCharacterId
                    Surface(
                        color = ShinobiNavySurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isSel) ShinobiOrange else ShinobiBorder)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sh.name, style = MaterialTheme.typography.titleMedium, color = ShinobiWhite)
                                Text("${sh.title.get(lang)} • Rank ${sh.unlockRankStage}", style = MaterialTheme.typography.bodyMedium, color = ShinobiMuted)
                            }
                            Button(
                                onClick = { onUnlockOrSelectShinobi(sh) },
                                enabled = !isSel && (unlocked || save.coins >= sh.unlockCoins),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    when {
                                        isSel -> Strings.t("selected", lang)
                                        unlocked -> Strings.t("select", lang)
                                        else -> "${sh.unlockCoins} c"
                                    }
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
fun MissionsScreen(
    save: PlayerSaveData,
    onClaimMission: (MissionDef) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = save.settings.language
    var tab by remember { mutableIntStateOf(0) }
    val filtered = remember(tab) {
        when (tab) {
            0 -> ShinobiCatalog.missions.filter { it.category == MissionCategory.DAILY }
            1 -> ShinobiCatalog.missions.filter { it.category in listOf(MissionCategory.COMBAT, MissionCategory.TRAINING, MissionCategory.RANK) }
            else -> ShinobiCatalog.missions.filter { it.category == MissionCategory.ACHIEVEMENT }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ShinobiNavy, ShinobiBlack)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        ScreenTopHeader(Strings.t("menu_missions", lang), onBack, lang)

        TabRow(selectedTabIndex = tab, containerColor = ShinobiNavySurface, contentColor = ShinobiOrange) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(Strings.t("missions_daily", lang)) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(Strings.t("missions_general", lang)) })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text(Strings.t("missions_achievements", lang)) })
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { m ->
                val cur = (save.missionProgress[m.id] ?: 0).coerceAtMost(m.targetValue)
                val claimed = m.id in save.claimedMissionIds
                val ready = cur >= m.targetValue && !claimed
                Surface(
                    color = ShinobiNavySurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (ready) ShinobiGold else ShinobiBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.title.get(lang), style = MaterialTheme.typography.titleMedium, color = ShinobiWhite)
                                Text(m.description.get(lang), style = MaterialTheme.typography.bodyMedium, color = ShinobiMuted)
                                Text("+${m.rewardCoins} ${Strings.t("coins", lang)} • +${m.rewardXp} XP", style = MaterialTheme.typography.labelSmall, color = ShinobiGold)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onClaimMission(m) },
                                enabled = ready,
                                colors = ButtonDefaults.buttonColors(containerColor = ShinobiGold, contentColor = ShinobiBlack),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(if (claimed) Strings.t("claimed", lang) else Strings.t("claim_reward", lang))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (cur.toFloat() / m.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                            color = if (claimed) KonohaLeafGreen else ShinobiOrange,
                            trackColor = ShinobiNavyElevated
                        )
                        Text("$cur / ${m.targetValue}", style = MaterialTheme.typography.labelSmall, color = ChakraCyan)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    save: PlayerSaveData,
    onUpdateName: (String) -> Unit,
    onSelectCharacter: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = save.settings.language
    var nameInput by remember { mutableStateOf(save.playerName) }
    val winRate = if (save.totalBattles > 0) (save.totalWins * 100 / save.totalBattles) else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ShinobiNavy, ShinobiBlack)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        ScreenTopHeader(Strings.t("menu_profile", lang), onBack, lang)

        Surface(
            color = ShinobiNavySurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ShinobiBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(Strings.t("player_name", lang)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { onUpdateName(nameInput) },
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("OK")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${Strings.t("wins", lang)}: ${save.totalWins}", color = KonohaLeafGreen)
                    Text("${Strings.t("losses", lang)}: ${save.totalLosses}", color = CombatCrimson)
                    Text("${Strings.t("win_rate", lang)}: $winRate%", color = ShinobiGold)
                }
                Text(
                    text = "Rank: ${save.highestRankCleared}/15 • Roster: ${save.unlockedCharacterIds.size}/${ShinobiCatalog.allShinobi.size} • Skins: ${save.unlockedSkinIds.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChakraCyan
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(ShinobiCatalog.allShinobi, key = { it.id }) { s ->
                val unlocked = s.id in save.unlockedCharacterIds
                val prog = save.characterProgress[s.id] ?: CharacterProgress(s.id)
                val nextXp = SaveRepository.xpForNextLevel(prog.level).coerceAtLeast(1)
                val isSel = s.id == save.selectedCharacterId
                Surface(
                    color = ShinobiNavySurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isSel) ShinobiOrange else ShinobiBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${s.name} (Lv.${prog.level})", style = MaterialTheme.typography.titleMedium, color = if (unlocked) ShinobiWhite else ShinobiMuted)
                            Text("Jutsus: ${s.unlockedJutsus(prog.level).size}/${s.jutsus.size} • XP ${prog.xp}/$nextXp", style = MaterialTheme.typography.labelSmall, color = ChakraCyan)
                        }
                        if (unlocked) {
                            Button(
                                onClick = { onSelectCharacter(s.id) },
                                enabled = !isSel,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(if (isSel) Strings.t("selected", lang) else Strings.t("select", lang))
                            }
                        } else {
                            Text(Strings.t("locked", lang), color = ShinobiMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    save: PlayerSaveData,
    onUpdateSettings: ((SettingsData) -> SettingsData) -> Unit,
    onResetSettings: () -> Unit,
    onExportBackup: () -> String,
    onImportBackup: (String) -> Boolean,
    onReplayIntro: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = save.settings
    val lang = s.language
    val context = LocalContext.current
    var backupInput by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ShinobiNavy, ShinobiBlack)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        ScreenTopHeader(Strings.t("menu_settings", lang), onBack, lang)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            item {
                SettingsCard(Strings.t("settings_language", lang)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { l ->
                            FilterChip(
                                selected = s.language == l,
                                onClick = { onUpdateSettings { it.copy(language = l) } },
                                label = { Text(l.displayName) },
                                modifier = Modifier.testTag("lang_${l.code}")
                            )
                        }
                    }
                }
            }

            item {
                SettingsCard("${Strings.t("settings_graphics", lang)} & ${Strings.t("settings_fps", lang)}") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GraphicsQuality.entries.forEach { g ->
                            FilterChip(
                                selected = s.graphics == g,
                                onClick = { onUpdateSettings { it.copy(graphics = g) } },
                                label = { Text(g.name) }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TargetFps.entries.forEach { f ->
                            FilterChip(
                                selected = s.targetFps == f,
                                onClick = { onUpdateSettings { it.copy(targetFps = f) } },
                                label = { Text("${f.hz} FPS") }
                            )
                        }
                    }
                }
            }

            item {
                SettingsCard(Strings.t("settings_audio", lang)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(Strings.t("settings_mute", lang), color = ShinobiWhite)
                        Switch(checked = s.audio.muted, onCheckedChange = { m -> onUpdateSettings { it.copy(audio = it.audio.copy(muted = m)) } })
                    }
                    LabeledSlider(Strings.t("settings_master", lang), s.audio.masterVolume) { v ->
                        onUpdateSettings { it.copy(audio = it.audio.copy(masterVolume = v)) }
                    }
                    LabeledSlider(Strings.t("settings_music", lang), s.audio.musicVolume) { v ->
                        onUpdateSettings { it.copy(audio = it.audio.copy(musicVolume = v)) }
                    }
                    LabeledSlider(Strings.t("settings_sfx", lang), s.audio.sfxVolume) { v ->
                        onUpdateSettings { it.copy(audio = it.audio.copy(sfxVolume = v)) }
                    }
                    LabeledSlider(Strings.t("settings_voice", lang), s.audio.voiceVolume) { v ->
                        onUpdateSettings { it.copy(audio = it.audio.copy(voiceVolume = v)) }
                    }
                }
            }

            item {
                SettingsCard(Strings.t("settings_controls", lang)) {
                    LabeledSlider(Strings.t("settings_btn_size", lang), s.controls.buttonScale, 0.8f..1.35f) { v ->
                        onUpdateSettings { it.copy(controls = it.controls.copy(buttonScale = v)) }
                    }
                    LabeledSlider(Strings.t("settings_joy_size", lang), s.controls.joystickSize, 0.8f..1.35f) { v ->
                        onUpdateSettings { it.copy(controls = it.controls.copy(joystickSize = v)) }
                    }
                    LabeledSlider(Strings.t("settings_sensitivity", lang), s.controls.sensitivity, 0.6f..1.6f) { v ->
                        onUpdateSettings { it.copy(controls = it.controls.copy(sensitivity = v)) }
                    }
                    LabeledSlider("Joystick X", s.controls.joystickOffsetX, -40f..60f) { v ->
                        onUpdateSettings { it.copy(controls = it.controls.copy(joystickOffsetX = v)) }
                    }
                    LabeledSlider("Action Pad X", s.controls.actionPadOffsetX, -60f..40f) { v ->
                        onUpdateSettings { it.copy(controls = it.controls.copy(actionPadOffsetX = v)) }
                    }
                }
            }

            item {
                SettingsCard(Strings.t("settings_save_backup", lang)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val json = onExportBackup()
                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cb.setPrimaryClip(ClipData.newPlainText("UltraNinjaSave", json))
                                backupInput = json
                                statusMsg = Strings.t("save_copied", lang)
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text(Strings.t("settings_export_save", lang))
                        }
                        OutlinedButton(
                            onClick = {
                                statusMsg = if (onImportBackup(backupInput)) Strings.t("save_restored", lang) else Strings.t("save_invalid", lang)
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text(Strings.t("settings_import_save", lang))
                        }
                    }
                    OutlinedTextField(
                        value = backupInput,
                        onValueChange = { backupInput = it },
                        label = { Text("JSON") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                    )
                    if (statusMsg.isNotBlank()) {
                        Text(statusMsg, color = ShinobiGold, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onReplayIntro, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text(Strings.t("settings_replay_intro", lang), color = ChakraCyan)
                    }
                    OutlinedButton(onClick = onResetSettings, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text(Strings.t("settings_reset", lang), color = CombatCrimson)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${Strings.t("settings_credits", lang)}: Ultra Ninja Storm 3D — Original OpenGL ES Cel-Shaded Engine & Synthesized Audio. Offline Save v2.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiMuted
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = ShinobiNavySurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ShinobiBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = ShinobiOrange)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = ShinobiWhite)
            Text(String.format("%.2f", value), style = MaterialTheme.typography.labelSmall, color = ChakraCyan)
        }
        Slider(value = value.coerceIn(range), onValueChange = onChange, valueRange = range)
    }
}
