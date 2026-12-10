package uk.tsundokus.features.settings.presentation.licenses

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import com.mikepenz.aboutlibraries.ui.compose.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.variant.LibraryDetailMode
import uk.tsundokus.core.presentation.navigation.bottomBarClearance

// The app module generates the AboutLibraries JSON: it depends on every module, so it sees every library.
@Composable
fun LicensesRoot(
    loadLibraries: suspend () -> String,
    modifier: Modifier = Modifier,
) {
    val libraries by produceLibraries { loadLibraries() }
    LibrariesContainer(
        libraries = libraries,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomBarClearance()),
        detailMode = LibraryDetailMode.Sheet,
    )
}
