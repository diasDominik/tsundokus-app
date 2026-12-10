package uk.tsundokus.composeapp.deeplink

import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import uk.tsundokus.features.authentication.presentation.navigation.EmailVerification
import uk.tsundokus.features.authentication.presentation.navigation.ResetPassword
import kotlinx.serialization.serializer
import uk.tsundokus.features.orders.presentation.navigation.ORDER_LINK_PATH
import uk.tsundokus.features.orders.presentation.navigation.SERIES_LINK_PATH
import uk.tsundokus.features.orders.presentation.navigation.SeriesDetail
import uk.tsundokus.features.orders.presentation.navigation.OrderDetail

// Server-emitted link paths (see notification EmailService): {origin}{path}?token=<token>.
private const val VERIFY_PATH = "/api/auth/verify"
private const val RESET_PATH = "/api/auth/reset-password"

// [UriDeepLinkMatcher] matches scheme and authority exactly, so one is registered per origin the link can
// arrive from, the dev origin included.
fun buildDeepLinkMatchers(devBaseUrl: String): List<UriDeepLinkMatcher<NavKey>> {
    val dev = DeepLinkUri(devBaseUrl)
    val origins =
        buildSet {
            add("https" to "tsundokus.uk")
            add("tsundokus" to "tsundokus.uk")
            add("https" to "dev.tsundokus.uk")
            add("tsundokus" to "dev.tsundokus.uk")
            val devScheme = dev.getScheme()
            val devAuthority = dev.getAuthority()
            if (devScheme != null && devAuthority != null) add(devScheme to devAuthority)
        }

    return origins.flatMap { (scheme, authority) ->
        listOf(
            UriDeepLinkMatcher(
                uriPattern = DeepLinkUri("$scheme://$authority$VERIFY_PATH?token={token}"),
                serializer = serializer<EmailVerification>(),
            ),
            UriDeepLinkMatcher(
                uriPattern = DeepLinkUri("$scheme://$authority$RESET_PATH?token={token}"),
                serializer = serializer<ResetPassword>(),
            ),
            UriDeepLinkMatcher(
                uriPattern = DeepLinkUri("$scheme://$authority$ORDER_LINK_PATH/{orderId}"),
                serializer = serializer<OrderDetail>(),
            ),
            UriDeepLinkMatcher(
                uriPattern = DeepLinkUri("$scheme://$authority$SERIES_LINK_PATH/{seriesKey}"),
                serializer = serializer<SeriesDetail>(),
            ),
        )
    }
}

fun List<UriDeepLinkMatcher<NavKey>>.matchOrNull(uri: String): NavKey? {
    val request = DeepLinkRequest(uri)
    return firstNotNullOfOrNull { it.match(request)?.key }
}
