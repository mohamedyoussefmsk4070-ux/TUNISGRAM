package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf

val ProfessionalAccountCategories = listOf(
    "Creator",
    "Entrepreneur",
    "Photographer",
    "Local Business",
    "Artist",
    "Restaurant & Café"
)

@Immutable
data class AccountModeSettings(
    val isPrivateAccount: Boolean = false,
    val isProfessionalAccount: Boolean = false,
    val professionalCategory: String = "Creator"
) {
    val summaryLabel: String
        get() = when {
            isProfessionalAccount -> "Professional • $professionalCategory"
            isPrivateAccount -> "Private Account"
            else -> "Public Personal"
        }
}

val LocalAccountModeSettings = compositionLocalOf { AccountModeSettings() }

object AccountModePrefs {
    private const val PREFS_NAME = "tunisgram_account_mode_prefs"
    private const val KEY_PRIVATE = "is_private_account"
    private const val KEY_PRO = "is_professional_account"
    private const val KEY_PRO_CATEGORY = "professional_category"

    fun load(context: Context): AccountModeSettings {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isPro = prefs.getBoolean(KEY_PRO, false)
        // Mirror Instagram rule: Professional accounts are public
        val isPrivate = if (isPro) false else prefs.getBoolean(KEY_PRIVATE, false)
        val category = prefs.getString(KEY_PRO_CATEGORY, "Creator")
            ?.takeIf { it.isNotBlank() }
            ?: "Creator"
        return AccountModeSettings(
            isPrivateAccount = isPrivate,
            isProfessionalAccount = isPro,
            professionalCategory = category
        )
    }

    fun save(context: Context, settings: AccountModeSettings) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_PRIVATE, settings.isPrivateAccount)
            .putBoolean(KEY_PRO, settings.isProfessionalAccount)
            .putString(KEY_PRO_CATEGORY, settings.professionalCategory)
            .apply()
    }
}
