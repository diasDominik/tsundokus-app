package uk.tsundokus.core.data.networking

internal const val API_KEY_HEADER = "x-api-key"

private const val MASK = "***"

private val SECRET_JSON_FIELD =
    Regex(
        "\"(password|currentPassword|newPassword|accessToken|refreshToken|token)\"\\s*:\\s*\"(?:[^\"\\\\]|\\\\.)*\"",
    )

/** The order WebSocket authenticates in its query string, since browsers can't set WebSocket headers. */
private val SECRET_QUERY_PARAMETER = Regex("([?&](?:token|apiKey)=)[^&#\\s]*")

// Applied to everything the HTTP client logs, release builds included.
internal fun redactSecrets(message: String): String =
    message
        .replace(SECRET_JSON_FIELD) { match -> "\"${match.groupValues[1]}\":\"$MASK\"" }
        .replace(SECRET_QUERY_PARAMETER) { match -> match.groupValues[1] + MASK }
