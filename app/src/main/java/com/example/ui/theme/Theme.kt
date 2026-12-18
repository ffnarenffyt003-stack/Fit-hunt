package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalHunterColors = staticCompositionLocalOf {
    hunterExtendedColors(HunterThemeId.SHADOW_HUNTER, darkTheme = true)
}

val HunterShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object HunterTheme {
    val extended: HunterExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHunterColors.current
}

@Composable
fun HunterAiTheme(
    themeId: HunterThemeId = HunterThemeId.SHADOW_HUNTER,
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = hunterColorScheme(themeId, darkTheme)
    val extendedColors = hunterExtendedColors(themeId, darkTheme)

    CompositionLocalProvider(LocalHunterColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HunterTypography,
            shapes = HunterShapes,
            content = content
        )
    }
}
