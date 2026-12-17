package com.example.ui.theme

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

enum class AppIconStyle(
    val code: String,
    val title: String,
    val subtitle: String,
    val badgeText: String
) {
    CLASSIC(
        code = "CLASSIC",
        title = "TunisGram Classic",
        subtitle = "Sidi Cobalt & Gold",
        badgeText = "TN"
    ),
    MSAKEN(
        code = "MSAKEN",
        title = "Style Msaken",
        subtitle = "Olive Grove & Sahel Sunset",
        badgeText = "MSAKEN"
    ),
    ETOILE_SAHEL(
        code = "ETOILE_SAHEL",
        title = "Étoile du Sahel",
        subtitle = "Rouge & Étoile d'Or",
        badgeText = "ESS ★"
    ),
    SIDI_BOU(
        code = "SIDI_BOU",
        title = "Sidi Bou Said",
        subtitle = "Cobalt & Bougainvillea",
        badgeText = "SIDI BOU"
    ),
    MEDINA(
        code = "MEDINA",
        title = "Medina Gold",
        subtitle = "Brass Lantern Amber",
        badgeText = "MEDINA"
    );

    companion object {
        fun fromCode(raw: String?): AppIconStyle =
            entries.firstOrNull { it.code == raw } ?: CLASSIC
    }
}

val LocalAppIconStyle = compositionLocalOf { AppIconStyle.CLASSIC }

object AppIconPrefs {
    private const val PREFS_NAME = "tunisgram_app_icon_prefs"
    private const val KEY_STYLE = "app_icon_style"

    fun load(context: Context): AppIconStyle {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppIconStyle.fromCode(prefs.getString(KEY_STYLE, AppIconStyle.CLASSIC.code))
    }

    fun saveAndApply(context: Context, style: AppIconStyle) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_STYLE, style.code).apply()

        // Toggle optional Msaken launcher shortcut alias without ever disabling MainActivity
        runCatching {
            val pm = appContext.packageManager
            val msakenAlias = ComponentName(appContext.packageName, "com.example.MsakenLauncherAlias")
            val targetState = if (style == AppIconStyle.MSAKEN) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            pm.setComponentEnabledSetting(
                msakenAlias,
                targetState,
                PackageManager.DONT_KILL_APP
            )
        }
    }
}

@Composable
fun AppStyleIconBadge(
    style: AppIconStyle,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape((size.value * 0.24f).dp)
    when (style) {
        AppIconStyle.MSAKEN -> {
            Image(
                painter = painterResource(id = R.drawable.ic_app_style_msaken),
                contentDescription = "Msaken style app icon",
                contentScale = ContentScale.Crop,
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .border(1.dp, Color(0xFFFFD466).copy(alpha = 0.65f), shape)
            )
        }

        AppIconStyle.ETOILE_SAHEL -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF99001A),
                                Color(0xFFD00024),
                                Color(0xFFFF334F)
                            )
                        )
                    )
                    .border(1.2.dp, Color(0xFFFFD54F), shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Étoile Sportive du Sahel icon",
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.62f)
                )
            }
        }

        AppIconStyle.CLASSIC -> {
            Image(
                painter = painterResource(id = R.drawable.ic_tunisgram_logo_1797504428032),
                contentDescription = "Classic TunisGram app icon",
                contentScale = ContentScale.Crop,
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .border(1.dp, Color.White.copy(alpha = 0.35f), shape)
            )
        }

        AppIconStyle.SIDI_BOU -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0052A3),
                                Color(0xFF1E88E5),
                                Color(0xFFD62976)
                            )
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.45f), shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = "Sidi Bou Said app icon",
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.56f)
                )
            }
        }

        AppIconStyle.MEDINA -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF8C4A08),
                                Color(0xFFD49B35),
                                Color(0xFFFEDA75)
                            )
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.5f), shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "Medina Gold app icon",
                    tint = Color(0xFF2B1600),
                    modifier = Modifier.size(size * 0.54f)
                )
            }
        }
    }
}
