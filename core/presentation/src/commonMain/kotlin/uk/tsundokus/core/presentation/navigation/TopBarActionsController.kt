package uk.tsundokus.core.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavKey
import uk.tsundokus.core.presentation.util.UiText

/**
 * Keyed by [NavKey] so the scaffold only shows the current destination's, and predictive-back previews of
 * other screens never clobber it.
 */
class TopBarActionsController {
    private val actions = mutableStateMapOf<NavKey, @Composable () -> Unit>()
    private val overrides = mutableStateMapOf<NavKey, ScreenTopBarSpec>()

    fun publishActions(
        key: NavKey,
        content: @Composable () -> Unit,
    ) {
        actions[key] = content
    }

    fun clearActions(key: NavKey) {
        actions.remove(key)
    }

    fun actionsFor(key: NavKey?): (@Composable () -> Unit)? = key?.let { actions[it] }

    fun publishOverride(
        key: NavKey,
        spec: ScreenTopBarSpec,
    ) {
        overrides[key] = spec
    }

    fun clearOverride(key: NavKey) {
        overrides.remove(key)
    }

    fun overrideFor(key: NavKey?): ScreenTopBarSpec? = key?.let { overrides[it] }

    private val fabHidden = mutableStateMapOf<NavKey, Boolean>()

    fun hideFab(key: NavKey) {
        fabHidden[key] = true
    }

    fun showFab(key: NavKey) {
        fabHidden.remove(key)
    }

    fun isFabHiddenFor(key: NavKey?): Boolean = key != null && fabHidden[key] == true
}

class ScreenTopBarSpec(
    val title: UiText,
    val navigationAction: TopBarAction,
    val onNavigationClick: () -> Unit,
    val actions: @Composable () -> Unit,
)

val LocalTopBarActionsController = staticCompositionLocalOf<TopBarActionsController?> { null }

/** Re-published every recomposition so captured state (a submit flag, say) stays current. */
@Composable
fun TopBarActions(
    key: NavKey,
    content: @Composable () -> Unit,
) {
    val controller = LocalTopBarActionsController.current ?: return
    SideEffect { controller.publishActions(key, content) }
    DisposableEffect(controller, key) {
        onDispose { controller.clearActions(key) }
    }
}

@Composable
fun OverrideTopBar(
    key: NavKey,
    title: UiText,
    navigationAction: TopBarAction,
    onNavigationClick: () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    val controller = LocalTopBarActionsController.current ?: return
    SideEffect {
        controller.publishOverride(
            key,
            ScreenTopBarSpec(title, navigationAction, onNavigationClick, actions),
        )
    }
    DisposableEffect(controller, key) {
        onDispose { controller.clearOverride(key) }
    }
}

@Composable
fun HideFab(key: NavKey) {
    val controller = LocalTopBarActionsController.current ?: return
    DisposableEffect(controller, key) {
        controller.hideFab(key)
        onDispose { controller.showFab(key) }
    }
}
