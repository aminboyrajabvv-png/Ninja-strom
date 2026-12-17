package com.example.game.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.game.data.ShinobiCatalog
import com.example.game.engine3d.GameGLRenderer
import com.example.game.engine3d.GameGLSurfaceView
import com.example.game.engine3d.Scene3DMode
import com.example.game.i18n.Strings
import com.example.game.model.*
import com.example.game.storage.SaveRepository
import com.example.ui.theme.*
import kotlin.math.hypot

@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    sizeDp: Dp = 122.dp,
    sensitivity: Float = 1.0f,
    onMove: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadiusPx = remember { mutableStateOf(120f) }

    Box(
        modifier = modifier
            .size(sizeDp)
            .testTag("virtual_joystick")
            .pointerInput(sensitivity) {
                maxRadiusPx.value = (size.width * 0.36f).coerceAtLeast(30f)
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val center = Offset(size.width / 2f, size.height / 2f)
                    fun emit(pos: Offset) {
                        val dx = (pos.x - center.x) * sensitivity
                        val dy = (pos.y - center.y) * sensitivity
                        val dist = hypot(dx, dy)
                        val r = maxRadiusPx.value
                        val clamped = if (dist > r && dist > 0f) {
                            Offset(dx / dist * r, dy / dist * r)
                        } else {
                            Offset(dx, dy)
                        }
                        knobOffset = clamped
                        onMove((clamped.x / r).coerceIn(-1f, 1f), (clamped.y / r).coerceIn(-1f, 1f))
                    }
                    emit(down.position)
                    while (true) {
                        val ev = awaitPointerEvent()
                        val ptr = ev.changes.firstOrNull { it.id == down.id } ?: ev.changes.firstOrNull()
                        if (ptr == null || !ptr.pressed || ev.type == PointerEventType.Release) {
                            knobOffset = Offset.Zero
                            onMove(0f, 0f)
                            break
                        }
                        emit(ptr.position)
                        ptr.consume()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            drawCircle(
                color = ShinobiBlack.copy(alpha = 0.45f),
                radius = r
            )
            drawCircle(
                color = ShinobiOrange.copy(alpha = 0.65f),
                radius = r - 2f,
                style = Stroke(width = 3f)
            )
            drawCircle(
                color = ChakraCyan.copy(alpha = 0.25f),
                radius = r * 0.55f,
                style = Stroke(width = 1.5f)
            )
            val knobCenter = Offset(center.x + knobOffset.x, center.y + knobOffset.y)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ShinobiOrangeBright, ShinobiOrange),
                    center = knobCenter,
                    radius = r * 0.36f
                ),
                radius = r * 0.34f,
                center = knobCenter
            )
        }
    }
}

@Composable
fun CombatActionButton(
    label: String,
    accentColor: Color,
    sizeDp: Dp = 56.dp,
    cooldownSec: Float = 0f,
    enabled: Boolean = true,
    testTag: String,
    onPressChanged: ((Boolean) -> Unit)? = null,
    onClick: () -> Unit = {}
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.90f else 1f, label = "btnScale")
    val effectiveSize = if (sizeDp < 48.dp) 48.dp else sizeDp

    Box(
        modifier = Modifier
            .size(effectiveSize)
            .scale(scale)
            .testTag(testTag)
            .clip(CircleShape)
            .background(
                if (!enabled || cooldownSec > 0f) ShinobiBlack.copy(alpha = 0.65f)
                else accentColor.copy(alpha = 0.26f)
            )
            .border(
                width = 2.dp,
                color = if (!enabled || cooldownSec > 0f) ShinobiMuted.copy(alpha = 0.4f) else accentColor,
                shape = CircleShape
            )
            .pointerInput(enabled, cooldownSec) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    if (enabled && cooldownSec <= 0f) {
                        pressed = true
                        onPressChanged?.invoke(true)
                        onClick()
                    }
                    while (true) {
                        val ev = awaitPointerEvent()
                        val ptr = ev.changes.firstOrNull { it.id == down.id }
                        if (ptr == null || !ptr.pressed) {
                            pressed = false
                            onPressChanged?.invoke(false)
                            break
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (cooldownSec > 0.1f) "${cooldownSec.toInt() + 1}s" else label,
            color = if (!enabled || cooldownSec > 0f) ShinobiMuted else ShinobiWhite,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
fun TopProfileStrip(
    save: PlayerSaveData,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val lang = save.settings.language
    val selected = ShinobiCatalog.getShinobi(save.selectedCharacterId)
    val prog = save.characterProgress[selected.id] ?: CharacterProgress(selected.id)
    val nextXp = SaveRepository.xpForNextLevel(prog.level).coerceAtLeast(1)
    val xpFrac = (prog.xp.toFloat() / nextXp).coerceIn(0f, 1f)

    Surface(
        color = ShinobiBlack.copy(alpha = 0.78f),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ShinobiBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile clickable badge
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenProfile)
                    .padding(4.dp)
                    .testTag("top_profile_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(ShinobiOrange, ShinobiGold))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, contentDescription = Strings.t("menu_profile", lang), tint = ShinobiBlack)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${save.playerName} • ${selected.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = ShinobiWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Lv.${prog.level}",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = ShinobiOrange
                        )
                        Spacer(Modifier.width(8.dp))
                        LinearProgressIndicator(
                            progress = { xpFrac },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = ChakraCyan,
                            trackColor = ShinobiNavyElevated
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            // Coins Pill
            Surface(
                color = ShinobiNavyElevated,
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ShinobiGold.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.MonetizationOn,
                        contentDescription = Strings.t("coins", lang),
                        tint = ShinobiGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${save.coins}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ShinobiGold
                    )
                }
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("top_settings_button")
            ) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = Strings.t("menu_settings", lang),
                    tint = ShinobiWhite
                )
            }
        }
    }
}

@Composable
fun ShinobiPreview3DCard(
    shinobi: ShinobiDef,
    skin: SkinDef,
    weapon: WeaponDef?,
    graphics: GraphicsQuality,
    modifier: Modifier = Modifier
) {
    val renderer = remember {
        GameGLRenderer().apply {
            sceneMode = Scene3DMode.PREVIEW_PEDESTAL
        }
    }
    LaunchedEffect(shinobi.id, skin.id, weapon?.id, graphics) {
        renderer.hubShinobi = shinobi
        renderer.hubSkin = skin
        renderer.hubWeapon = weapon
        renderer.graphicsQuality = graphics
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ShinobiBlack)
            .border(1.dp, ShinobiBorder, RoundedCornerShape(16.dp))
    ) {
        AndroidView(
            factory = { ctx -> GameGLSurfaceView(ctx, renderer, allowOrbitDrag = true) },
            modifier = Modifier.fillMaxSize()
        )
    }
}
