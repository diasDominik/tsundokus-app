package uk.tsundokus.features.orders.presentation.navigation
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable
import tsundokuapp.features.orders.presentation.generated.resources.Res
import tsundokuapp.features.orders.presentation.generated.resources.nav_add_order
import tsundokuapp.features.orders.presentation.generated.resources.nav_coming_up
import tsundokuapp.features.orders.presentation.generated.resources.nav_edit_order
import tsundokuapp.features.orders.presentation.generated.resources.nav_export_orders
import tsundokuapp.features.orders.presentation.generated.resources.nav_orders
import tsundokuapp.features.orders.presentation.generated.resources.nav_reading
import tsundokuapp.features.orders.presentation.generated.resources.nav_report_delay
import tsundokuapp.features.orders.presentation.generated.resources.nav_scan_to_receive
import tsundokuapp.features.orders.presentation.generated.resources.nav_series
import tsundokuapp.features.orders.presentation.generated.resources.nav_stats
import uk.tsundokus.core.designsystem.icon.TsundokuIcons
import uk.tsundokus.core.presentation.navigation.FabAction
import uk.tsundokus.core.presentation.navigation.LoggableNavKey
import uk.tsundokus.core.presentation.navigation.LoggedIn
import uk.tsundokus.core.presentation.navigation.ScreenWithFab
import uk.tsundokus.core.presentation.navigation.ScreenWithTopBar
import uk.tsundokus.core.presentation.navigation.TopBarAction
import uk.tsundokus.core.presentation.navigation.TopLevelTab
import uk.tsundokus.core.presentation.util.UiText
import uk.tsundokus.features.orders.presentation.addeditorder.OrderPrefill

@Serializable
data object Orders : LoggableNavKey(), TopLevelTab, ScreenWithFab {
    override val icon: ImageVector
        @Composable
        get() = TsundokuIcons.ShoppingCart
    override val selectedIcon: ImageVector
        @Composable
        get() = TsundokuIcons.ShoppingCart
    override val label: UiText = UiText.Resource(Res.string.nav_orders)

    override val fabAction: FabAction = FabAction.AddOrder
}

@Serializable
data object ReadingList : LoggableNavKey(), TopLevelTab {
    override val icon: ImageVector
        @Composable
        get() = TsundokuIcons.List
    override val selectedIcon: ImageVector
        @Composable
        get() = TsundokuIcons.List
    override val label: UiText = UiText.Resource(Res.string.nav_reading)
}

@Serializable
data object SeriesList : LoggableNavKey(), TopLevelTab {
    override val icon: ImageVector
        @Composable
        get() = TsundokuIcons.LibraryBooks
    override val selectedIcon: ImageVector
        @Composable
        get() = TsundokuIcons.LibraryBooks
    override val label: UiText = UiText.Resource(Res.string.nav_series)
}

@Serializable
data object Stats : LoggableNavKey(), TopLevelTab {
    override val icon: ImageVector
        @Composable
        get() = TsundokuIcons.BarChart
    override val selectedIcon: ImageVector
        @Composable
        get() = TsundokuIcons.BarChart
    override val label: UiText = UiText.Resource(Res.string.nav_stats)
}

/** One series, by its key (see seriesKey): the title with case, punctuation and volume number dropped. */
@Serializable
data class SeriesDetail(val seriesKey: String) : LoggableNavKey(), LoggedIn, ScreenWithTopBar {
    override val topBarTitle: UiText get() = UiText.DynamicString("")
    override val topBarAction: TopBarAction get() = TopBarAction.Back
}

@Serializable
data object ComingUp : LoggableNavKey(), LoggedIn, ScreenWithTopBar {
    override val topBarTitle: UiText get() = UiText.Resource(Res.string.nav_coming_up)
    override val topBarAction: TopBarAction get() = TopBarAction.Back
}

@Serializable
data class OrderDetail(val orderId: String) : LoggableNavKey(), LoggedIn, ScreenWithTopBar {
    override val topBarTitle: UiText get() = UiText.DynamicString("")
    override val topBarAction: TopBarAction get() = TopBarAction.Back
}

/**
 * A new order. [isbn] is set when it was started from a scanned barcode nothing matched, [prefill]
 * when it continues a series, [shared] when a screenshot or text was shared into the app to start it.
 */
@Serializable
data class AddOrder(
    val isbn: String = "",
    val prefill: OrderPrefill? = null,
    val shared: SharedIsbnSource? = null,
) : LoggableNavKey(),
    LoggedIn,
    ScreenWithTopBar {
    override val topBarTitle: UiText get() = UiText.Resource(Res.string.nav_add_order)
    override val topBarAction: TopBarAction get() = TopBarAction.Close
}

/** What another app shared into Tsundoku to start an order with: the ISBN is read out of it. */
@Serializable
sealed interface SharedIsbnSource {
    /** Selected text, or a shop page's link, which often carries the ISBN (or Amazon's ISBN-10). */
    @Serializable
    data class Text(val text: String) : SharedIsbnSource

    /** A screenshot or photo, by the URI the sharing app granted access to. */
    @Serializable
    data class Image(val uri: String) : SharedIsbnSource
}

@Serializable
data class EditOrder(val orderId: String) : LoggableNavKey(), LoggedIn, ScreenWithTopBar {
    override val topBarTitle: UiText get() = UiText.Resource(Res.string.nav_edit_order)
    override val topBarAction: TopBarAction get() = TopBarAction.Close
}

@Serializable
data object ScanToReceive : LoggableNavKey(), LoggedIn, ScreenWithTopBar {
    override val topBarTitle: UiText get() = UiText.Resource(Res.string.nav_scan_to_receive)
    override val topBarAction: TopBarAction get() = TopBarAction.Close
}

/** Saving every order as a CSV or JSON file; reached from Settings. */
@Serializable
data object ExportOrders : LoggableNavKey(), LoggedIn, ScreenWithTopBar {
    override val topBarTitle: UiText get() = UiText.Resource(Res.string.nav_export_orders)
    override val topBarAction: TopBarAction get() = TopBarAction.Back
}

@Serializable
data class ReportDelay(val orderId: String) : LoggableNavKey(), LoggedIn, ScreenWithTopBar {
    override val topBarTitle: UiText get() = UiText.Resource(Res.string.nav_report_delay)
    override val topBarAction: TopBarAction get() = TopBarAction.Close
}
