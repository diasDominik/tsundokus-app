package uk.tsundokus.composeapp.navigation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass

/** Phones get a bar that floats above the content; desktop and the web keep the full-width one. */
expect val usesFloatingNavigationBar: Boolean

val FLOATING_BAR_HEIGHT = 64.dp
val FLOATING_BAR_GAP = 20.dp

/** Liquid glass over whatever scrolls underneath it from [backdrop], which the content marks as its source. */
@Composable
fun FloatingNavigationBar(
    backdrop: HazeState,
    modifier: Modifier = Modifier,
    items: @Composable RowScope.() -> Unit,
) {
    val tint = MaterialTheme.colorScheme.surfaceContainer
    val glass =
        remember(tint) {
            GlassStyle.regular.then {
                shape(RoundedCornerShape(FLOATING_BAR_HEIGHT / 2))
                tint(tint.copy(alpha = 0.3f))
                // Without the glass shader (Android before 13) the bar needs to be near opaque to keep labels readable.
                fallbackColor(tint.copy(alpha = 0.95f))
            }
        }
    Row(
        // Wide enough for five labelled tabs, without stretching across a landscape phone.
        modifier =
            modifier
                .padding(horizontal = 16.dp)
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .height(FLOATING_BAR_HEIGHT)
                .hazeGlass(HazeInput.Sources(backdrop), glass)
                .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = items,
    )
}
