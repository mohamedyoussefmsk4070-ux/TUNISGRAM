package com.example.ui.theme

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Immutable
data class LiquidGlassSettings(
    val enabled: Boolean = true,
    val level: Float = 0.65f // 0.1f .. 1.0f
) {
    val percent: Int get() = (level.coerceIn(0.1f, 1.0f) * 100f).toInt()

    val tierLabel: String
        get() = when {
            !enabled -> "Off"
            level < 0.38f -> "Subtle Mist"
            level < 0.72f -> "Balanced Glass"
            else -> "Crystal Liquid"
        }
}

val LocalLiquidGlassSettings = compositionLocalOf { LiquidGlassSettings() }

// Iconic Instagram Sunset + Sidi Bou Said Cobalt ring gradient
val InstagramTunisRingColors = listOf(
    Color(0xFFFEDA75), // Warm gold
    Color(0xFFFA7E1E), // Sunset orange
    Color(0xFFD62976), // Bougainvillea magenta
    Color(0xFF962FBF), // Twilight violet
    Color(0xFF0052A3)  // Sidi Bou Said cobalt
)

object LiquidGlassPrefs {
    private const val PREFS_NAME = "tunisgram_liquid_glass_prefs"
    private const val KEY_ENABLED = "liquid_glass_enabled"
    private const val KEY_LEVEL = "liquid_glass_level"

    fun load(context: Context): LiquidGlassSettings {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean(KEY_ENABLED, true)
        val level = prefs.getFloat(KEY_LEVEL, 0.65f).coerceIn(0.1f, 1.0f)
        return LiquidGlassSettings(enabled = enabled, level = level)
    }

    fun save(context: Context, settings: LiquidGlassSettings) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_ENABLED, settings.enabled)
            .putFloat(KEY_LEVEL, settings.level.coerceIn(0.1f, 1.0f))
            .apply()
    }
}

/**
 * Ambient Mediterranean + Instagram sunset canvas behind screens so Liquid Glass surfaces
 * genuinely refract luminous color when Liquid Glass is enabled.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalLiquidGlassSettings.current
    val appTheme = LocalAppColorTheme.current
    val dark = isSystemInDarkTheme()
    val baseBg = MaterialTheme.colorScheme.background

    val orbTopLeft = if (appTheme == AppColorTheme.ETOILE_SAHEL) Color(0xFFD00024) else Color(0xFF0066CC)
    val orbMidRight = if (appTheme == AppColorTheme.ETOILE_SAHEL) Color(0xFFE5A100) else Color(0xFFD62976)
    val orbBottomLeft = if (appTheme == AppColorTheme.ETOILE_SAHEL) Color(0xFFFF3B54) else Color(0xFFFA7E1E)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
            .then(
                if (glass.enabled) {
                    val auraStrength = (0.14f + glass.level * 0.24f).coerceIn(0.12f, 0.42f)
                    Modifier.drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    orbTopLeft.copy(alpha = if (dark) auraStrength * 1.15f else auraStrength),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.14f, size.height * 0.12f),
                                radius = size.minDimension * 0.85f
                            ),
                            radius = size.minDimension * 0.85f,
                            center = Offset(size.width * 0.14f, size.height * 0.12f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    orbMidRight.copy(alpha = if (dark) auraStrength * 0.95f else auraStrength * 0.78f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.88f, size.height * 0.42f),
                                radius = size.minDimension * 0.78f
                            ),
                            radius = size.minDimension * 0.78f,
                            center = Offset(size.width * 0.88f, size.height * 0.42f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    orbBottomLeft.copy(alpha = if (dark) auraStrength * 0.75f else auraStrength * 0.65f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.22f, size.height * 0.84f),
                                radius = size.minDimension * 0.72f
                            ),
                            radius = size.minDimension * 0.72f,
                            center = Offset(size.width * 0.22f, size.height * 0.84f)
                        )
                    }
                } else {
                    Modifier
                }
            ),
        content = content
    )
}

/**
 * Applies authentic Liquid Glass translucency, specular diagonal highlight, and crystal rim border
 * scaled dynamically by [LiquidGlassSettings.level], or clean solid Instagram surface when OFF.
 */
@Composable
fun Modifier.liquidGlassSurface(
    shape: Shape = RoundedCornerShape(22.dp),
    elevated: Boolean = false
): Modifier {
    val glass = LocalLiquidGlassSettings.current
    val dark = isSystemInDarkTheme()
    val solidSurface = MaterialTheme.colorScheme.surface
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    if (!glass.enabled) {
        return this
            .clip(shape)
            .background(solidSurface, shape)
            .border(width = 0.5.dp, color = outlineColor.copy(alpha = 0.45f), shape = shape)
    }

    val level = glass.level.coerceIn(0.1f, 1.0f)
    // Higher Liquid Glass level -> more transparent frosted body + stronger specular sheen & crystal rim
    val bodyAlpha = if (dark) {
        (0.78f - level * 0.34f).coerceIn(0.36f, 0.82f)
    } else {
        (0.92f - level * 0.36f).coerceIn(0.48f, 0.94f)
    }
    val sheenTopAlpha = if (dark) {
        (0.08f + level * 0.18f) * if (elevated) 1.2f else 1f
    } else {
        (0.24f + level * 0.46f) * if (elevated) 1.15f else 1f
    }
    val sheenBottomAlpha = if (dark) 0.02f + level * 0.05f else 0.06f + level * 0.14f
    val borderTopAlpha = if (dark) 0.18f + level * 0.42f else 0.45f + level * 0.48f
    val borderBottomAlpha = if (dark) 0.06f + level * 0.14f else 0.14f + level * 0.22f

    val glassBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = sheenTopAlpha.coerceIn(0f, 0.85f)),
            solidSurface.copy(alpha = bodyAlpha),
            solidSurface.copy(alpha = (bodyAlpha - 0.06f).coerceAtLeast(0.28f)),
            Color.White.copy(alpha = sheenBottomAlpha.coerceIn(0f, 0.4f))
        )
    )

    val appTheme = LocalAppColorTheme.current
    val rimAccent = if (appTheme == AppColorTheme.ETOILE_SAHEL) Color(0xFFFF8896) else Color(0xFF7CB8FF)

    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = borderTopAlpha.coerceIn(0f, 0.95f)),
            rimAccent.copy(alpha = (0.12f + level * 0.26f).coerceIn(0f, 0.5f)),
            Color.White.copy(alpha = borderBottomAlpha.coerceIn(0f, 0.55f))
        )
    )

    return this
        .clip(shape)
        .background(brush = glassBrush, shape = shape)
        .border(width = (0.8f + level * 0.65f).dp, brush = rimBrush, shape = shape)
}
