package uk.tsundokus.core.domain.legal

/**
 * Not derived from the backend URL: the app can point at another server, but the policy must resolve to
 * the published document. Shared so the sign-up notice and the settings row can't drift apart.
 */
object LegalUrls {
    const val PRIVACY_POLICY = "https://github.com/diasDominik/tsundokus-app/blob/main/PRIVACY.md"
}
