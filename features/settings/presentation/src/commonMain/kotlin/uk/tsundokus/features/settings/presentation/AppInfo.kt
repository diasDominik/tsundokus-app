package uk.tsundokus.features.settings.presentation

import uk.tsundokus.core.data.AppBuildInfo

// The version is a placeholder in a translatable sentence, so a translation cannot reorder or lose it.
internal object AppInfo {
    const val NAME = "Tsundoku"
    val VERSION: String = AppBuildInfo.version
}
