package com.avenyx.app.ui.theme

import android.content.Context

object ThemePreference {

    private const val PREF_NAME = "theme_pref"

    private const val KEY_THEME = "theme_mode"

    const val LIGHT = "light"

    const val DARK = "dark"

    const val SYSTEM = "system"

    fun saveTheme(
        context: Context,
        theme: String
    ) {

        val prefs =
            context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
            )

        prefs.edit()
            .putString(KEY_THEME, theme)
            .apply()
    }

    fun getTheme(
        context: Context
    ): String {

        val prefs =
            context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
            )

        return prefs.getString(
            KEY_THEME,
            SYSTEM
        ) ?: SYSTEM
    }
}