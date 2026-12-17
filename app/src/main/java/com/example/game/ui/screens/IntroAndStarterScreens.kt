package com.example.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.game.data.ShinobiCatalog
import com.example.game.engine3d.GameGLRenderer
import com.example.game.engine3d.GameGLSurfaceView
import com.example.game.engine3d.Scene3DMode
import com.example.game.i18n.Strings
import com.example.game.model.AppLanguage
import com.example.game.model.GraphicsQuality
import com.example.game.ui.components.ShinobiPreview3DCard
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun StoryIntroScreen(
    language: AppLanguage,
    graphics: GraphicsQuality,
    onSelectLanguage: (AppLanguage) -> Unit,
    onFinishIntro: () -> Unit
) {
    val renderer = remember {
        GameGLRenderer().apply {
            sceneMode = Scene3DMode.INTRO_CINEMATIC
            graphicsQuality = graphics
        }
    }
    var chapter by remember { mutableIntStateOf(0) }
    val lines = remember(language) {
        listOf(
            Strings.t("intro_line_1", language),
            Strings.t("intro_line_2", language),
            Strings.t("intro_line_3", language)
        )
    }

    LaunchedEffect(Unit) {
        delay(3500)
        chapter = 1
        delay(3500)
        chapter = 2
    }

    Box(modifier = Modifier.fillMaxSize().background(ShinobiBlack)) {
        // Live 3D Konoha panoramic flyover
        AndroidView(
            factory = { ctx -> GameGLSurfaceView(ctx, renderer, allowOrbitDrag = false) },
            modifier = Modifier.fillMaxSize()
        )

        // Subtle anime vignette + key art top blend
        Image(
            painter = painterResource(id = R.drawable.img_konoha_banner_1797528350510),
            contentDescription = "Konoha Sunset Panorama",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .align(Alignment.TopCenter)
                .alpha(0.32f)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ShinobiBlack.copy(alpha = 0.65f),
                            ShinobiBlack.copy(alpha = 0.10f),
                            ShinobiBlack.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Title + Quick language switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Strings.t("app_title", language),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ShinobiOrange
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(lang.name) }
                        )
                    }
                }
            }

            // Bottom cinematic subtitle box & controls
            Surface(
                color = ShinobiBlack.copy(alpha = 0.82f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ShinobiOrange.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    AnimatedContent(targetState = lines[chapter], label = "introSubtitle") { text ->
                        Text(
                            text = text,
                            style = MaterialTheme.typography.titleMedium,
                            color = ShinobiWhite
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onFinishIntro,
                            modifier = Modifier.testTag("skip_intro_button")
                        ) {
                            Text(Strings.t("skip_intro", language), color = ShinobiMuted)
                        }
                        Button(
                            onClick = {
                                if (chapter < 2) chapter++ else onFinishIntro()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ShinobiOrange, contentColor = ShinobiBlack),
                            modifier = Modifier.testTag("continue_intro_button")
                        ) {
                            Text(Strings.t("continue_btn", language), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StarterSelectScreen(
    language: AppLanguage,
    graphics: GraphicsQuality,
    onConfirmStarter: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val starters = remember { ShinobiCatalog.starterShinobi }
    var selectedId by remember { mutableStateOf(starters.first().id) }
    val selected = starters.find { it.id == selectedId } ?: starters.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ShinobiNavy, ShinobiBlack)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        Text(
            text = Strings.t("choose_starter_title", language),
            style = MaterialTheme.typography.headlineMedium,
            color = ShinobiOrange
        )
        Text(
            text = Strings.t("choose_starter_sub", language),
            style = MaterialTheme.typography.bodyMedium,
            color = ShinobiMuted
        )

        Spacer(Modifier.height(12.dp))

        // Live 3D rotating shinobi preview
        ShinobiPreview3DCard(
            shinobi = selected,
            skin = selected.skins.first(),
            weapon = ShinobiCatalog.weapons.first(),
            graphics = graphics,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        Spacer(Modifier.height(12.dp))

        // Character stats & signature jutsus
        Surface(
            color = ShinobiNavySurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ShinobiBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(selected.name, style = MaterialTheme.typography.titleLarge, color = ShinobiWhite)
                    Text(selected.title.get(language), style = MaterialTheme.typography.labelSmall, color = ShinobiGold)
                }
                Text(
                    text = "${selected.fightingStyle.get(language)} • HP ${selected.baseHp.toInt()} • ATK ${selected.baseAttack.toInt()} • SPD ${selected.baseSpeed}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChakraCyan
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Ultimate: ${selected.ultimateJutsu.name.get(language)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ShinobiOrangeBright
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(starters, key = { it.id }) { s ->
                val isSel = s.id == selectedId
                FilterChip(
                    selected = isSel,
                    onClick = { selectedId = s.id },
                    label = { Text(s.name.substringBefore(" ")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ShinobiOrange,
                        selectedLabelColor = ShinobiBlack
                    ),
                    modifier = Modifier.testTag("starter_chip_${s.id}")
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { onConfirmStarter(selectedId) },
            colors = ButtonDefaults.buttonColors(containerColor = ShinobiOrange, contentColor = ShinobiBlack),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("confirm_starter_button")
        ) {
            Text(Strings.t("confirm_starter", language), style = MaterialTheme.typography.titleLarge)
        }
    }
}
