package com.example.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.data.ShinobiCatalog
import com.example.game.i18n.Strings
import com.example.game.model.*
import com.example.game.network.LanLobbyState
import com.example.game.network.LanMultiplayerManager
import com.example.ui.theme.*

@Composable
fun ScreenTopHeader(title: String, onBack: () -> Unit, lang: AppLanguage) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = Strings.t("back", lang), tint = ShinobiWhite)
        }
        Spacer(Modifier.width(6.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium, color = ShinobiOrange)
    }
}

@Composable
fun RankModeScreen(
    save: PlayerSaveData,
    onStartBattle: (BattleConfig) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = save.settings.language
    val unlockedChars = ShinobiCatalog.allShinobi.filter { it.id in save.unlockedCharacterIds }
    var selectedPlayerId by remember { mutableStateOf(save.selectedCharacterId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ShinobiNavy, ShinobiBlack)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        ScreenTopHeader(Strings.t("menu_rank", lang), onBack, lang)

        Text(Strings.t("select_fighter", lang), style = MaterialTheme.typography.labelLarge, color = ChakraCyan)
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(unlockedChars, key = { it.id }) { s ->
                val lvl = save.characterProgress[s.id]?.level ?: 1
                FilterChip(
                    selected = s.id == selectedPlayerId,
                    onClick = { selectedPlayerId = s.id },
                    label = { Text("${s.name.substringBefore(" ")} Lv.$lvl") }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(ShinobiCatalog.rankStages, key = { it.stage }) { st ->
                val opp = ShinobiCatalog.getShinobi(st.opponentId)
                val isUnlocked = st.stage <= save.highestRankCleared + 1
                val isCleared = st.stage <= save.highestRankCleared
                Surface(
                    color = if (isUnlocked) ShinobiNavySurface else ShinobiBlack.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        when {
                            isCleared -> KonohaLeafGreen
                            isUnlocked -> ShinobiOrange
                            else -> ShinobiBorder
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = st.title.get(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isUnlocked) ShinobiWhite else ShinobiMuted
                                )
                                if (isCleared) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = KonohaLeafGreen, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                text = "VS ${opp.name} • ${ShinobiCatalog.arenaName(st.arenaId).get(lang)} • ${st.aiDifficulty.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShinobiMuted
                            )
                            Text(
                                text = "Rec Lv.${st.recommendedLevel} • +${st.rewardXp} XP • +${st.rewardCoins} ${Strings.t("coins", lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ShinobiGold
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        if (isUnlocked) {
                            Button(
                                onClick = {
                                    onStartBattle(
                                        BattleConfig(
                                            mode = BattleMode.RANK,
                                            playerCharacterId = selectedPlayerId,
                                            opponentCharacterIds = listOf(st.opponentId),
                                            arenaId = st.arenaId,
                                            aiDifficulty = st.aiDifficulty,
                                            rankStageNumber = st.stage
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ShinobiOrange, contentColor = ShinobiBlack),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("rank_stage_${st.stage}_btn")
                            ) {
                                Text(Strings.t("start_battle", lang), fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Icon(Icons.Filled.Lock, contentDescription = Strings.t("locked", lang), tint = ShinobiMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClassicModeScreen(
    save: PlayerSaveData,
    isTraining: Boolean,
    onStartBattle: (BattleConfig) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = save.settings.language
    val unlockedChars = ShinobiCatalog.allShinobi.filter { it.id in save.unlockedCharacterIds }
    var playerCharId by remember { mutableStateOf(save.selectedCharacterId) }
    var oppCharId by remember { mutableStateOf("sasuke") }
    var arenaId by remember { mutableStateOf(if (isTraining) ArenaId.TRAINING_FIELD else ArenaId.KONOHA_VILLAGE) }
    var difficulty by remember { mutableStateOf(AiDifficulty.CHUNIN) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ShinobiNavy, ShinobiBlack)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        ScreenTopHeader(
            if (isTraining) Strings.t("menu_training", lang) else Strings.t("menu_classic", lang),
            onBack,
            lang
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(Strings.t("select_fighter", lang), style = MaterialTheme.typography.titleMedium, color = ShinobiOrange)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(unlockedChars, key = { it.id }) { s ->
                        FilterChip(
                            selected = s.id == playerCharId,
                            onClick = { playerCharId = s.id },
                            label = { Text(s.name.substringBefore(" ")) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(Strings.t("select_opponent", lang), style = MaterialTheme.typography.titleMedium, color = CombatCrimson)
                    TextButton(onClick = {
                        oppCharId = ShinobiCatalog.allShinobi.random().id
                    }) {
                        Icon(Icons.Filled.Shuffle, contentDescription = null, tint = ChakraCyan)
                        Spacer(Modifier.width(4.dp))
                        Text(Strings.t("random_opponent", lang), color = ChakraCyan)
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ShinobiCatalog.allShinobi, key = { it.id }) { s ->
                        FilterChip(
                            selected = s.id == oppCharId,
                            onClick = { oppCharId = s.id },
                            label = { Text(s.name.substringBefore(" ")) }
                        )
                    }
                }
            }

            item {
                Text(Strings.t("select_arena", lang), style = MaterialTheme.typography.titleMedium, color = KonohaLeafGreen)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ArenaId.entries, key = { it.id }) { a ->
                        FilterChip(
                            selected = a == arenaId,
                            onClick = { arenaId = a },
                            label = { Text(ShinobiCatalog.arenaName(a).get(lang)) }
                        )
                    }
                }
            }

            if (!isTraining) {
                item {
                    Text(Strings.t("difficulty", lang), style = MaterialTheme.typography.titleMedium, color = ShinobiGold)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AiDifficulty.entries.forEach { d ->
                            FilterChip(
                                selected = difficulty == d,
                                onClick = { difficulty = d },
                                label = { Text(d.name) }
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                onStartBattle(
                    BattleConfig(
                        mode = if (isTraining) BattleMode.TRAINING else BattleMode.CLASSIC,
                        playerCharacterId = playerCharId,
                        opponentCharacterIds = listOf(oppCharId),
                        arenaId = arenaId,
                        aiDifficulty = difficulty
                    )
                )
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isTraining) KonohaLeafGreen else ShinobiOrange,
                contentColor = ShinobiBlack
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag(if (isTraining) "start_training_btn" else "start_classic_btn")
        ) {
            Text(Strings.t("start_battle", lang), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun LanMultiplayerScreen(
    save: PlayerSaveData,
    lobby: LanLobbyState,
    lanManager: LanMultiplayerManager,
    onBack: () -> Unit
) {
    BackHandler {
        lanManager.leaveRoom()
        onBack()
    }
    val lang = save.settings.language
    var ipInput by remember { mutableStateOf("192.168.43.1") }
    var selectedFormat by remember { mutableStateOf(LanFormat.ONE_V_ONE) }
    val unlockedChars = ShinobiCatalog.allShinobi.filter { it.id in save.unlockedCharacterIds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ShinobiNavy, ShinobiBlack)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        ScreenTopHeader(Strings.t("lan_title", lang), {
            lanManager.leaveRoom()
            onBack()
        }, lang)

        Surface(
            color = ShinobiNavySurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ChakraCyan.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Wifi, contentDescription = null, tint = ChakraCyan)
                Spacer(Modifier.width(10.dp))
                Text(Strings.t("lan_guide", lang), style = MaterialTheme.typography.bodyMedium, color = ShinobiWhite)
            }
        }

        Spacer(Modifier.height(10.dp))

        if (!lobby.inRoom) {
            // Format selector
            Text(Strings.t("lan_format", lang), style = MaterialTheme.typography.labelLarge, color = ShinobiOrange)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                LanFormat.entries.forEach { fmt ->
                    FilterChip(
                        selected = selectedFormat == fmt,
                        onClick = { selectedFormat = fmt },
                        label = { Text(fmt.label) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { lanManager.createHostRoom(save.playerName, save.selectedCharacterId, selectedFormat) },
                    colors = ButtonDefaults.buttonColors(containerColor = ShinobiOrange, contentColor = ShinobiBlack),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("lan_create_room_btn")
                ) {
                    Text(Strings.t("lan_create_room", lang), fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { lanManager.scanForRooms() },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("lan_scan_btn")
                ) {
                    Text(Strings.t("lan_scan_rooms", lang), color = ChakraCyan)
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ipInput,
                    onValueChange = { ipInput = it },
                    label = { Text("Host IP") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { lanManager.joinRoomByIp(ipInput, save.playerName, save.selectedCharacterId) },
                    modifier = Modifier.height(52.dp).testTag("lan_join_ip_btn")
                ) {
                    Text(Strings.t("lan_join_ip", lang))
                }
            }

            if (lobby.statusMessage.isNotBlank()) {
                Text(lobby.statusMessage, style = MaterialTheme.typography.bodyMedium, color = ShinobiGold, modifier = Modifier.padding(top = 6.dp))
            }

            Spacer(Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(lobby.discoveredRooms, key = { it.hostIp }) { room ->
                    Surface(
                        color = ShinobiNavyElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { lanManager.joinRoomByIp(room.hostIp, save.playerName, save.selectedCharacterId, room.port) }
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${room.roomName} (${room.hostIp})", color = ShinobiWhite)
                            Text("${room.format.label} • ${room.playerCount}p", color = ChakraCyan)
                        }
                    }
                }
            }
        } else {
            // Inside active LAN Lobby
            Surface(
                color = ShinobiNavySurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ShinobiOrange),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Room IP: ${lobby.hostIp}:${lobby.port} • ${lobby.format.label}", style = MaterialTheme.typography.titleMedium, color = ChakraCyan)
                    if (lobby.latencyMs > 0) {
                        Text("Ping: ${lobby.latencyMs} ms", style = MaterialTheme.typography.labelSmall, color = KonohaLeafGreen)
                    }
                    if (lobby.isHost) {
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ArenaId.entries, key = { it.id }) { a ->
                                FilterChip(
                                    selected = lobby.arenaId == a,
                                    onClick = { lanManager.setArena(a) },
                                    label = { Text(ShinobiCatalog.arenaName(a).get(lang)) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(Strings.t("select_fighter", lang), style = MaterialTheme.typography.labelLarge, color = ShinobiGold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                items(unlockedChars, key = { it.id }) { s ->
                    val takenByOther = lobby.players.any { it.characterId == s.id && !it.isHost && lobby.isHost } ||
                        lobby.players.count { it.characterId == s.id } > 0
                    FilterChip(
                        selected = lobby.players.any { it.characterId == s.id },
                        onClick = { lanManager.selectCharacterInLobby(s.id) },
                        enabled = !takenByOther,
                        label = { Text(s.name.substringBefore(" ")) }
                    )
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(lobby.players, key = { it.playerId }) { p ->
                    Surface(
                        color = ShinobiNavyElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("${p.name} ${if (p.isHost) "(HOST)" else ""}", color = ShinobiWhite)
                                Text("Team ${p.team} • ${ShinobiCatalog.getShinobi(p.characterId).name}", color = ChakraCyan)
                            }
                            if (lobby.isHost && !p.isHost) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TextButton(onClick = { lanManager.switchPlayerTeam(p.playerId) }) { Text("Team") }
                                    TextButton(onClick = { lanManager.kickPlayer(p.playerId) }) { Text(Strings.t("lan_kick", lang), color = CombatCrimson) }
                                }
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { lanManager.leaveRoom() },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(Strings.t("lan_leave", lang), color = CombatCrimson)
                }
                if (lobby.isHost) {
                    Button(
                        onClick = { lanManager.startHostMatch() },
                        colors = ButtonDefaults.buttonColors(containerColor = ShinobiOrange, contentColor = ShinobiBlack),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("lan_start_match_btn")
                    ) {
                        Text(Strings.t("lan_start_match", lang), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
