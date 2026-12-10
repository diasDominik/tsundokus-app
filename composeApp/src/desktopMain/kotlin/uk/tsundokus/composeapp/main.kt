package uk.tsundokus.composeapp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import uk.tsundokus.composeapp.deeplink.DeepLinkHandler
import java.awt.Desktop

fun main(args: Array<String>) {
    args.firstOrNull { it.startsWith("https://") || it.startsWith("tsundokus://") }
        ?.let { DeepLinkHandler.onDeepLink(it) }

    if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.APP_OPEN_URI)) {
        Desktop.getDesktop().setOpenURIHandler { event ->
            DeepLinkHandler.onDeepLink(event.uri.toString())
        }
    }

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Tsundoku",
        ) {
            App()
        }
    }
}
