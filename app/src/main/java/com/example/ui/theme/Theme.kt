package com.example.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppColorTheme(
    val code: String,
    val title: String,
    val subtitle: String,
    val badgeText: String
) {
    TUNIS_CLASSIC(
        code = "TUNIS_CLASSIC",
        title = "Tunis Classic",
        subtitle = "Sidi Bou Cobalt & Carthage Gold",
        badgeText = "TUNIS"
    ),
    ETOILE_SAHEL(
        code = "ETOILE_SAHEL",
        title = "Étoile Sportive du Sahel",
        subtitle = "Rouge, Blanc & Étoile d'Or • Sousse",
        badgeText = "ESS ★"
    );

    companion object {
        fun fromCode(raw: String?): AppColorTheme =
            entries.firstOrNull { it.code == raw } ?: TUNIS_CLASSIC
    }
}

val LocalAppColorTheme = compositionLocalOf { AppColorTheme.TUNIS_CLASSIC }

object AppThemePrefs {
    private const val PREFS_NAME = "tunisgram_color_theme_prefs"
    private const val KEY_THEME = "app_color_theme"

    fun load(context: Context): AppColorTheme {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppColorTheme.fromCode(prefs.getString(KEY_THEME, AppColorTheme.TUNIS_CLASSIC.code))
    }

    fun save(context: Context, theme: AppColorTheme) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME, theme.code).apply()
    }
}

private val LightColorScheme = lightColorScheme(
    primary = SidiCobalt,
    onPrimary = Color.White,
    primaryContainer = SidiAzureLight,
    onPrimaryContainer = SidiCobaltDeep,
    secondary = HarissaTerracotta,
    onSecondary = Color.White,
    secondaryContainer = HarissaSoft,
    onSecondaryContainer = Color(0xFF4A1504),
    tertiary = CarthageGold,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFECC6),
    onTertiaryContainer = Color(0xFF3E2800),
    background = LimestoneWhite,
    onBackground = MedinaInk,
    surface = LimestoneSurface,
    onSurface = MedinaInk,
    surfaceVariant = SandVariant,
    onSurfaceVariant = MedinaMuted,
    surfaceContainerLow = Color(0xFFF7F4EE),
    surfaceContainer = Color(0xFFF3EFE6),
    surfaceContainerHigh = Color(0xFFECE6DA),
    outline = WarmOutline,
    outlineVariant = Color(0xFFE7E0D5),
    error = BougainvilleaRose,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltGlow,
    onPrimary = Color(0xFF002D5C),
    primaryContainer = CobaltDarkContainer,
    onPrimaryContainer = SidiAzureLight,
    secondary = TerracottaGlow,
    onSecondary = Color(0xFF531A08),
    secondaryContainer = TerracottaDarkContainer,
    onSecondaryContainer = HarissaSoft,
    tertiary = GoldGlow,
    onTertiary = Color(0xFF3E2800),
    tertiaryContainer = Color(0xFF5C3E00),
    onTertiaryContainer = Color(0xFFFFECC6),
    background = MidnightNavy,
    onBackground = MidnightText,
    surface = MidnightSurface,
    onSurface = MidnightText,
    surfaceVariant = MidnightContainer,
    onSurfaceVariant = MidnightSubtle,
    surfaceContainerLow = Color(0xFF0F1B2D),
    surfaceContainer = MidnightSurface,
    surfaceContainerHigh = MidnightContainer,
    outline = MidnightOutline,
    outlineVariant = Color(0xFF22334D),
    error = Color(0xFFFF88AC),
    onError = Color(0xFF5A0A26)
)

private val EssLightColorScheme = lightColorScheme(
    primary = EssCrimson,
    onPrimary = Color.White,
    primaryContainer = EssRoseLight,
    onPrimaryContainer = EssCrimsonDeep,
    secondary = EssStarGold,
    onSecondary = Color.White,
    secondaryContainer = EssStarGoldSoft,
    onSecondaryContainer = Color(0xFF473000),
    tertiary = Color(0xFF9E001C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE5E8),
    onTertiaryContainer = Color(0xFF47000A),
    background = EssStadiumWhite,
    onBackground = EssInk,
    surface = Color.White,
    onSurface = EssInk,
    surfaceVariant = EssSurfaceVariant,
    onSurfaceVariant = EssMuted,
    surfaceContainerLow = Color(0xFFFFF4F5),
    surfaceContainer = Color(0xFFFCECEE),
    surfaceContainerHigh = Color(0xFFF6DFE3),
    outline = EssOutline,
    outlineVariant = Color(0xFFF0D4D9),
    error = Color(0xFFB00020),
    onError = Color.White
)

private val EssDarkColorScheme = darkColorScheme(
    primary = EssRedGlow,
    onPrimary = Color(0xFF59000E),
    primaryContainer = EssRedDarkContainer,
    onPrimaryContainer = EssRoseLight,
    secondary = EssGoldGlow,
    onSecondary = Color(0xFF3E2B00),
    secondaryContainer = Color(0xFF5C4000),
    onSecondaryContainer = EssStarGoldSoft,
    tertiary = Color(0xFFFF9AA5),
    onTertiary = Color(0xFF5C0011),
    tertiaryContainer = Color(0xFF660013),
    onTertiaryContainer = Color(0xFFFFDAD9),
    background = EssDarkBg,
    onBackground = EssDarkText,
    surface = EssDarkSurface,
    onSurface = EssDarkText,
    surfaceVariant = EssDarkContainer,
    onSurfaceVariant = EssDarkSubtle,
    surfaceContainerLow = Color(0xFF1A090D),
    surfaceContainer = EssDarkSurface,
    surfaceContainerHigh = EssDarkContainer,
    outline = EssDarkOutline,
    outlineVariant = Color(0xFF421C25),
    error = Color(0xFFFF8A98),
    onError = Color(0xFF59000E)
)

val TunisGramShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TunisGramTheme(
    appColorTheme: AppColorTheme = AppColorTheme.TUNIS_CLASSIC,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when (appColorTheme) {
        AppColorTheme.TUNIS_CLASSIC -> if (darkTheme) DarkColorScheme else LightColorScheme
        AppColorTheme.ETOILE_SAHEL -> if (darkTheme) EssDarkColorScheme else EssLightColorScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = TunisGramTypography,
        shapes = TunisGramShapes,
        content = content
    )
}
