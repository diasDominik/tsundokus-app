package uk.tsundokus.features.orders.presentation.widgets

import android.os.Build
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey

enum class WidgetBackground {
    SOLID,

    TRANSLUCENT,

    NONE,
}

/** On the bare wallpaper only the user can tell whether light or dark text reads better. */
enum class WidgetTextTone { AUTOMATIC, LIGHT, DARK }

enum class WidgetPalette {
    WALLPAPER,

    TSUNDOKU,
}

/** Kept in the widget's Glance state, so two widgets of the same kind can differ. */
data class WidgetStyle(
    val background: WidgetBackground = WidgetBackground.SOLID,
    val textTone: WidgetTextTone = WidgetTextTone.AUTOMATIC,
    val palette: WidgetPalette = WidgetPalette.WALLPAPER,
    val showHeading: Boolean = true,
    val showReleases: Boolean = true,
    val showDetail: Boolean = true,
) {
    val usesWallpaperColors: Boolean
        get() = palette == WidgetPalette.WALLPAPER && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    fun writeTo(preferences: MutablePreferences) {
        preferences[BACKGROUND] = background.name
        preferences[TEXT_TONE] = textTone.name
        preferences[PALETTE] = palette.name
        preferences[SHOW_HEADING] = showHeading
        preferences[SHOW_RELEASES] = showReleases
        preferences[SHOW_DETAIL] = showDetail
    }

    fun toPreferences(): Preferences = mutablePreferencesOf().also(::writeTo)

    companion object {
        private val BACKGROUND = stringPreferencesKey("style.background")
        private val TEXT_TONE = stringPreferencesKey("style.textTone")
        private val PALETTE = stringPreferencesKey("style.palette")
        private val SHOW_HEADING = booleanPreferencesKey("style.showHeading")
        private val SHOW_RELEASES = booleanPreferencesKey("style.showReleases")
        private val SHOW_DETAIL = booleanPreferencesKey("style.showDetail")

        fun from(preferences: Preferences): WidgetStyle {
            val defaults = WidgetStyle()
            return WidgetStyle(
                background = enumOr(preferences[BACKGROUND], defaults.background),
                textTone = enumOr(preferences[TEXT_TONE], defaults.textTone),
                palette = enumOr(preferences[PALETTE], defaults.palette),
                showHeading = preferences[SHOW_HEADING] ?: defaults.showHeading,
                showReleases = preferences[SHOW_RELEASES] ?: defaults.showReleases,
                showDetail = preferences[SHOW_DETAIL] ?: defaults.showDetail,
            )
        }

        private inline fun <reified E : Enum<E>> enumOr(
            name: String?,
            default: E,
        ): E = enumValues<E>().firstOrNull { it.name == name } ?: default
    }
}
