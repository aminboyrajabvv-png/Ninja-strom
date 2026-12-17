package com.example.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.game.data.ShinobiCatalog
import com.example.game.engine3d.GameGLRenderer
import com.example.game.engine3d.GameGLSurfaceView
import com.example.game.engine3d.Scene3DMode
import com.example.game.i18n.Strings
import com.example.game.model.AppScreen
import com.example.game.model.CharacterProgress
import com.example.game.model.PlayerSaveData
import com.example.game.ui.components.TopProfileStrip
import com.example.game.ui.components.VirtualJoystick
import com.example.ui.theme.*

private data class HubMenuItem(
    val screen: AppScreen,
    val labelKey: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String
)

@Composable
fun KonohaHubScreen(
    save: PlayerSaveData,
    onNavigate: (AppScreen) -> Unit
) {
    val lang = save.settings.language
    val shinobi = ShinobiCatalog.getShinobi(save.selectedCharacterId)
    val prog = save.characterProgress[shinobi.id] ?: CharacterProgress(shinobi.id)
    val skin = shinobi.skins.find { it.id == prog.selectedSkinId } ?: shinobi.skins.first()
    val weapon = ShinobiCatalog.getWeapon(save.equippedWeaponId)

    val renderer = remember {
        GameGLRenderer().apply {
            sceneMode = Scene3DMode.KONOHA_HUB
        }
    }

    LaunchedEffect(shinobi.id, skin.id, weapon.id, save.settings.graphics, save.settings.targetFps) {
        renderer.hubShinobi = shinobi
        renderer.hubSkin = skin
        renderer.hubWeapon = weapon
        renderer.graphicsQuality = save.settings.graphics
        renderer.targetFps = save.settings.targetFps
    }

    val menuItems = remember {
        listOf(
            HubMenuItem(AppScreen.RANK_MODE, "menu_rank", Icons.Filled.EmojiEvents, ShinobiOrange, "menu_rank"),
            HubMenuItem(AppScreen.CLASSIC_MODE, "menu_classic", Icons.Filled.SportsMma, CombatCrimson, "menu_classic"),
            HubMenuItem(AppScreen.LAN_MULTIPLAYER, "menu_multiplayer", Icons.Filled.Wifi, ChakraCyan, "menu_multiplayer"),
            HubMenuItem(AppScreen.TRAINING_MODE, "menu_training", Icons.Filled.FitnessCenter, KonohaLeafGreen, "menu_training"),
            HubMenuItem(AppScreen.SHOP, "menu_shop", Icons.Filled.ShoppingBag, ShinobiGold, "menu_shop"),
            HubMenuItem(AppScreen.MISSIONS, "menu_missions", Icons.Filled.AssignmentTurnedIn, ShinobiOrangeBright, "menu_missions"),
            HubMenuItem(AppScreen.PROFILE, "menu_profile", Icons.Filled.Badge, ChakraBlue, "menu_profile"),
            HubMenuItem(AppScreen.SETTINGS, "menu_settings", Icons.Filled.Settings, ShinobiMuted, "menu_settings")
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(ShinobiBlack)) {
        // Live interactive 3D Konoha Village
        AndroidView(
            factory = { ctx -> GameGLSurfaceView(ctx, renderer, allowOrbitDrag = true) },
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                TopProfileStrip(
                    save = save,
                    onOpenProfile = { onNavigate(AppScreen.PROFILE) },
                    onOpenSettings = { onNavigate(AppScreen.SETTINGS) }
                )
                Surface(
                    color = ShinobiBlack.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Text(
                        text = Strings.t("hub_walk_hint", lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = ShinobiWhite.copy(alpha = 0.85f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Bottom overlay: Left joystick to roam Konoha + Right/Bottom Anime Menu Dock
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, ShinobiBlack.copy(alpha = 0.84f))
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                val isWide = maxWidth > 620.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        VirtualJoystick(
                            sizeDp = (104f * save.settings.controls.joystickSize).dp,
                            sensitivity = save.settings.controls.sensitivity,
                            onMove = { jx, jz ->
                                renderer.hubJoyX = jx
                                renderer.hubJoyZ = jz
                            }
                        )
                        Spacer(Modifier.width(16.dp))
                        HubMenuGrid(menuItems, lang, onNavigate, Modifier.weight(1f), columns = 4)
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            VirtualJoystick(
                                sizeDp = (92f * save.settings.controls.joystickSize).dp,
                                sensitivity = save.settings.controls.sensitivity,
                                onMove = { jx, jz ->
                                    renderer.hubJoyX = jx
                                    renderer.hubJoyZ = jz
                                }
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        HubMenuGrid(menuItems, lang, onNavigate, Modifier.fillMaxWidth(), columns = 4)
                    }
                }
            }
        }
    }
}

@Composable
private fun HubMenuGrid(
    items: List<HubMenuItem>,
    lang: com.example.game.model.AppLanguage,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier,
    columns: Int
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.heightIn(max = 160.dp)
    ) {
        items(items, key = { it.tag }) { item ->
            Surface(
                color = ShinobiNavySurface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, item.accent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onNavigate(item.screen) }
                    .testTag(item.tag)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = Strings.t(item.labelKey, lang),
                        tint = item.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = Strings.t(item.labelKey, lang),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp),
                        color = ShinobiWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
