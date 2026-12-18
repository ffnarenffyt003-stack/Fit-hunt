package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class HunterThemeId(
    val title: String,
    val subtitle: String,
    val tagline: String,
) {
    SHADOW_HUNTER(
        title = "Shadow Hunter",
        subtitle = "Obsidian & Electric Cyan System",
        tagline = "Awaken the Monarch within."
    ),
    SAIYAN_TRAINING(
        title = "Saiyan Training",
        subtitle = "Blazing Amber & Cobalt Ki",
        tagline = "Push past every limit."
    ),
    SHINOBI_DISCIPLINE(
        title = "Shinobi Discipline",
        subtitle = "Crimson Seal & Midnight Violet",
        tagline = "Precision in every strike."
    ),
    DEMON_SLAYER(
        title = "Demon Slayer Fantasy",
        subtitle = "Flame Coral & Breathing Aqua",
        tagline = "Master your breathing form."
    )
}

data class HunterExtendedColors(
    val accentGlow: Color,
    val secondaryGlow: Color,
    val cardBorder: Color,
    val panelSurface: Color,
    val xpBarStart: Color,
    val xpBarEnd: Color,
    val proteinColor: Color,
    val carbsColor: Color,
    val fatColor: Color,
    val waterColor: Color,
    val successColor: Color,
    val warningColor: Color,
    val rankColors: List<Color>,
    val gradientHeroStart: Color,
    val gradientHeroEnd: Color
)

fun hunterColorScheme(themeId: HunterThemeId, darkTheme: Boolean): ColorScheme {
    return when (themeId) {
        HunterThemeId.SHADOW_HUNTER -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFF38BDF8),
                onPrimary = Color(0xFF031926),
                primaryContainer = Color(0xFF0C2D48),
                onPrimaryContainer = Color(0xFFBBE7FF),
                secondary = Color(0xFF818CF8),
                onSecondary = Color(0xFF0E1238),
                secondaryContainer = Color(0xFF1F255E),
                onSecondaryContainer = Color(0xFFDDE1FF),
                tertiary = Color(0xFF22D3EE),
                onTertiary = Color(0xFF002026),
                background = Color(0xFF070B14),
                onBackground = Color(0xFFE6EEF8),
                surface = Color(0xFF0D1424),
                onSurface = Color(0xFFE6EEF8),
                surfaceVariant = Color(0xFF162038),
                onSurfaceVariant = Color(0xFF9FB0CC),
                outline = Color(0xFF2B3E63),
                error = Color(0xFFFF5C7A),
                onError = Color(0xFF33000B)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF0284C7),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD6F0FF),
                onPrimaryContainer = Color(0xFF002338),
                secondary = Color(0xFF4F46E5),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFE0E2FF),
                onSecondaryContainer = Color(0xFF151252),
                tertiary = Color(0xFF0891B2),
                onTertiary = Color.White,
                background = Color(0xFFF3F7FC),
                onBackground = Color(0xFF0C1524),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF0C1524),
                surfaceVariant = Color(0xFFE5ECF7),
                onSurfaceVariant = Color(0xFF43536E),
                outline = Color(0xFFB4C5DF),
                error = Color(0xFFDC2626),
                onError = Color.White
            )
        }

        HunterThemeId.SAIYAN_TRAINING -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFFF8A1F),
                onPrimary = Color(0xFF2B1200),
                primaryContainer = Color(0xFF522300),
                onPrimaryContainer = Color(0xFFFFDCC2),
                secondary = Color(0xFF3B82F6),
                onSecondary = Color(0xFF001A41),
                secondaryContainer = Color(0xFF143166),
                onSecondaryContainer = Color(0xFFD6E4FF),
                tertiary = Color(0xFFFACC15),
                onTertiary = Color(0xFF271F00),
                background = Color(0xFF090D18),
                onBackground = Color(0xFFF4F6FA),
                surface = Color(0xFF111829),
                onSurface = Color(0xFFF4F6FA),
                surfaceVariant = Color(0xFF1B253E),
                onSurfaceVariant = Color(0xFFAAB6CF),
                outline = Color(0xFF38476B),
                error = Color(0xFFFF5A5F),
                onError = Color(0xFF2B0003)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFFEA580C),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFFE5D3),
                onPrimaryContainer = Color(0xFF381200),
                secondary = Color(0xFF2563EB),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFDBEAFE),
                onSecondaryContainer = Color(0xFF0A215C),
                tertiary = Color(0xFFD97706),
                onTertiary = Color.White,
                background = Color(0xFFFFFBF7),
                onBackground = Color(0xFF141824),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF141824),
                surfaceVariant = Color(0xFFF3ECE6),
                onSurfaceVariant = Color(0xFF544E4A),
                outline = Color(0xFFD8CCC2),
                error = Color(0xFFDC2626),
                onError = Color.White
            )
        }

        HunterThemeId.SHINOBI_DISCIPLINE -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFF43F5E),
                onPrimary = Color(0xFF33000B),
                primaryContainer = Color(0xFF570D20),
                onPrimaryContainer = Color(0xFFFFD9E0),
                secondary = Color(0xFFA855F7),
                onSecondary = Color(0xFF220045),
                secondaryContainer = Color(0xFF3C1466),
                onSecondaryContainer = Color(0xFFEFDBFF),
                tertiary = Color(0xFF38BDF8),
                onTertiary = Color(0xFF001F2E),
                background = Color(0xFF09070F),
                onBackground = Color(0xFFF4EEF7),
                surface = Color(0xFF130E1E),
                onSurface = Color(0xFFF4EEF7),
                surfaceVariant = Color(0xFF201831),
                onSurfaceVariant = Color(0xFFB5A8C9),
                outline = Color(0xFF3D2E59),
                error = Color(0xFFFF6B6B),
                onError = Color(0xFF2B0000)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFFE11D48),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFFE0E7),
                onPrimaryContainer = Color(0xFF3F0012),
                secondary = Color(0xFF7C3AED),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFEDE2FF),
                onSecondaryContainer = Color(0xFF25005A),
                tertiary = Color(0xFF0284C7),
                onTertiary = Color.White,
                background = Color(0xFFFAF7FC),
                onBackground = Color(0xFF191322),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF191322),
                surfaceVariant = Color(0xFFEFE9F5),
                onSurfaceVariant = Color(0xFF544A64),
                outline = Color(0xFFD0C4DF),
                error = Color(0xFFDC2626),
                onError = Color.White
            )
        }

        HunterThemeId.DEMON_SLAYER -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFF2DD4BF),
                onPrimary = Color(0xFF00211D),
                primaryContainer = Color(0xFF08423B),
                onPrimaryContainer = Color(0xFFB8FFF4),
                secondary = Color(0xFFFB7185),
                onSecondary = Color(0xFF33000B),
                secondaryContainer = Color(0xFF591423),
                onSecondaryContainer = Color(0xFFFFDADF),
                tertiary = Color(0xFFF59E0B),
                onTertiary = Color(0xFF291800),
                background = Color(0xFF070C10),
                onBackground = Color(0xFFEBF5F3),
                surface = Color(0xFF0E171D),
                onSurface = Color(0xFFEBF5F3),
                surfaceVariant = Color(0xFF182630),
                onSurfaceVariant = Color(0xFF9EB5BD),
                outline = Color(0xFF2B414D),
                error = Color(0xFFFF5C7A),
                onError = Color(0xFF33000B)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF0D9488),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFCCFBF1),
                onPrimaryContainer = Color(0xFF002B26),
                secondary = Color(0xFFE11D48),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFFFE4E9),
                onSecondaryContainer = Color(0xFF3D0011),
                tertiary = Color(0xFFD97706),
                onTertiary = Color.White,
                background = Color(0xFFF4FAF9),
                onBackground = Color(0xFF0E1B1D),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF0E1B1D),
                surfaceVariant = Color(0xFFE3F0EE),
                onSurfaceVariant = Color(0xFF42595D),
                outline = Color(0xFFB5CECC),
                error = Color(0xFFDC2626),
                onError = Color.White
            )
        }
    }
}

fun hunterExtendedColors(themeId: HunterThemeId, darkTheme: Boolean): HunterExtendedColors {
    val rankPalette = listOf(
        Color(0xFF94A3B8), // E
        Color(0xFF34D399), // D
        Color(0xFF38BDF8), // C
        Color(0xFF818CF8), // B
        Color(0xFFC084FC), // A
        Color(0xFFFACC15), // S
        Color(0xFFFF4D6D)  // National Level
    )
    return when (themeId) {
        HunterThemeId.SHADOW_HUNTER -> HunterExtendedColors(
            accentGlow = Color(0xFF38BDF8),
            secondaryGlow = Color(0xFF818CF8),
            cardBorder = if (darkTheme) Color(0xFF26406E) else Color(0xFFBBD7F4),
            panelSurface = if (darkTheme) Color(0xFF0E172B) else Color(0xFFF9FCFF),
            xpBarStart = Color(0xFF06B6D4),
            xpBarEnd = Color(0xFF6366F1),
            proteinColor = Color(0xFF38BDF8),
            carbsColor = Color(0xFFF59E0B),
            fatColor = Color(0xFFA78BFA),
            waterColor = Color(0xFF22D3EE),
            successColor = Color(0xFF10B981),
            warningColor = Color(0xFFF59E0B),
            rankColors = rankPalette,
            gradientHeroStart = if (darkTheme) Color(0xFF0B162C) else Color(0xFFE0F2FE),
            gradientHeroEnd = if (darkTheme) Color(0xFF141132) else Color(0xFFE0E7FF)
        )
        HunterThemeId.SAIYAN_TRAINING -> HunterExtendedColors(
            accentGlow = Color(0xFFFF8A1F),
            secondaryGlow = Color(0xFF3B82F6),
            cardBorder = if (darkTheme) Color(0xFF4E3824) else Color(0xFFF5CBA7),
            panelSurface = if (darkTheme) Color(0xFF131A2D) else Color(0xFFFFFAF5),
            xpBarStart = Color(0xFFFF8A1F),
            xpBarEnd = Color(0xFFFACC15),
            proteinColor = Color(0xFF3B82F6),
            carbsColor = Color(0xFFFF8A1F),
            fatColor = Color(0xFFFACC15),
            waterColor = Color(0xFF38BDF8),
            successColor = Color(0xFF22C55E),
            warningColor = Color(0xFFF59E0B),
            rankColors = rankPalette,
            gradientHeroStart = if (darkTheme) Color(0xFF1F140A) else Color(0xFFFFEDD5),
            gradientHeroEnd = if (darkTheme) Color(0xFF0F1A36) else Color(0xFFDBEAFE)
        )
        HunterThemeId.SHINOBI_DISCIPLINE -> HunterExtendedColors(
            accentGlow = Color(0xFFF43F5E),
            secondaryGlow = Color(0xFFA855F7),
            cardBorder = if (darkTheme) Color(0xFF4C2142) else Color(0xFFF3C6D4),
            panelSurface = if (darkTheme) Color(0xFF150F21) else Color(0xFFFFF8FA),
            xpBarStart = Color(0xFFF43F5E),
            xpBarEnd = Color(0xFFA855F7),
            proteinColor = Color(0xFFF43F5E),
            carbsColor = Color(0xFFA855F7),
            fatColor = Color(0xFF38BDF8),
            waterColor = Color(0xFF22D3EE),
            successColor = Color(0xFF10B981),
            warningColor = Color(0xFFF59E0B),
            rankColors = rankPalette,
            gradientHeroStart = if (darkTheme) Color(0xFF240C1B) else Color(0xFFFFE4E6),
            gradientHeroEnd = if (darkTheme) Color(0xFF1B0E2E) else Color(0xFFF3E8FF)
        )
        HunterThemeId.DEMON_SLAYER -> HunterExtendedColors(
            accentGlow = Color(0xFF2DD4BF),
            secondaryGlow = Color(0xFFFB7185),
            cardBorder = if (darkTheme) Color(0xFF1D4D4B) else Color(0xFFA7E3DC),
            panelSurface = if (darkTheme) Color(0xFF0F1B22) else Color(0xFFF6FCFB),
            xpBarStart = Color(0xFF2DD4BF),
            xpBarEnd = Color(0xFFFB7185),
            proteinColor = Color(0xFF2DD4BF),
            carbsColor = Color(0xFFF59E0B),
            fatColor = Color(0xFFFB7185),
            waterColor = Color(0xFF38BDF8),
            successColor = Color(0xFF10B981),
            warningColor = Color(0xFFF59E0B),
            rankColors = rankPalette,
            gradientHeroStart = if (darkTheme) Color(0xFF0A2426) else Color(0xFFCCFBF1),
            gradientHeroEnd = if (darkTheme) Color(0xFF26111B) else Color(0xFFFFE4E6)
        )
    }
}
