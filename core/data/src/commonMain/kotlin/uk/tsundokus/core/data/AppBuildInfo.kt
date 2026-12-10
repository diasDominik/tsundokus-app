package uk.tsundokus.core.data

/** Public re-export of build-time app metadata. [BuildKonfig] itself is internal to this module. */
object AppBuildInfo {
    val version: String = BuildKonfig.APP_VERSION

    val baseUrl: String = BuildKonfig.BASE_URL_HTTP

    // Also needed on the WebSocket handshake.
    val apiKey: String = BuildKonfig.API_KEY
}
