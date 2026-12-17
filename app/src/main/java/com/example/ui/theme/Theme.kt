package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ShinobiDarkColorScheme = darkColorScheme(
    primary = ShinobiOrange,
    onPrimary = ShinobiBlack,
    primaryContainer = ShinobiOrangeBright,
    onPrimaryContainer = ShinobiBlack,
    secondary = ChakraCyan,
    onSecondary = ShinobiBlack,
    secondaryContainer = ShinobiNavyElevated,
    onSecondaryContainer = ShinobiWhite,
    tertiary = KonohaLeafGreen,
    onTertiary = ShinobiBlack,
    background = ShinobiNavy,
    onBackground = ShinobiWhite,
    surface = ShinobiNavySurface,
    onSurface = ShinobiWhite,
    surfaceVariant = ShinobiNavyElevated,
    onSurfaceVariant = ShinobiMuted,
    error = CombatCrimson,
    onError = ShinobiWhite,
    outline = ShinobiBorder
)

val ShinobiShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ShinobiDarkColorScheme,
        typography = ShinobiTypography,
        shapes = ShinobiShapes,
        content = content
    )
}
