package uk.tsundokus.features.orders.presentation.scanner

import androidx.compose.runtime.Composable
import io.github.vinceglb.filekit.PlatformFile

fun interface ImageTextReader {
    suspend fun read(image: PlatformFile): String
}

// Null on desktop and web: the order page is open in a browser on the same machine, so its ISBN can be copied.
@Composable
internal expect fun rememberImageTextReader(): ImageTextReader?
