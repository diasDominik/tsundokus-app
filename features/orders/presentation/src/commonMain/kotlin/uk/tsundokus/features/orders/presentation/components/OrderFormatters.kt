package uk.tsundokus.features.orders.presentation.components

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import tsundokuapp.features.orders.presentation.generated.resources.Res
import tsundokuapp.features.orders.presentation.generated.resources.order_row_cancelled
import tsundokuapp.features.orders.presentation.generated.resources.order_row_delayed
import tsundokuapp.features.orders.presentation.generated.resources.order_row_delayed_to
import tsundokuapp.features.orders.presentation.generated.resources.order_row_eta
import tsundokuapp.features.orders.presentation.generated.resources.order_row_eta_estimated
import tsundokuapp.features.orders.presentation.generated.resources.order_row_in_transit
import tsundokuapp.features.orders.presentation.generated.resources.order_row_ordered
import tsundokuapp.features.orders.presentation.generated.resources.order_row_ordered_on
import tsundokuapp.features.orders.presentation.generated.resources.order_row_received
import tsundokuapp.features.orders.presentation.generated.resources.order_row_received_on
import tsundokuapp.features.orders.presentation.generated.resources.order_row_releases
import uk.tsundokus.core.domain.preferences.AppCurrency
import uk.tsundokus.core.presentation.date.formatMediumDate
import uk.tsundokus.core.presentation.date.formatShortMonthYear
import uk.tsundokus.features.orders.domain.models.Order
import uk.tsundokus.features.orders.domain.models.OrderStatus
import uk.tsundokus.features.orders.domain.models.formatAmount
import uk.tsundokus.features.orders.domain.stats.ArrivalEstimate

// Date / price formatting. Dates are stored and compared as ISO `yyyy-MM-dd` strings (see
// uk.tsundokus.features.orders.domain.dates); only display goes through the platform formatter.

/**
 * Formats an ISO `yyyy-MM-dd` string in the viewer's locale (`7 Mar 2026`, `Mar 7, 2026`,
 * `2026年3月7日`). Blank input gives "", and an unparseable date is passed through as-is.
 */
fun fmtDate(iso: String): String {
    if (iso.isBlank()) return ""
    val parts = iso.split("-")
    if (parts.size != 3) return iso
    val year = parts[0].toIntOrNull() ?: return iso
    val month = parts[1].toIntOrNull() ?: return iso
    val day = parts[2].toIntOrNull() ?: return iso
    if (month !in 1..12 || day !in 1..31) return iso
    return formatMediumDate(year, month, day)
}

fun fmtMonth(yearMonth: String): String? {
    val parts = yearMonth.split('-')
    if (parts.size != 2) return null
    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull()?.takeIf { it in 1..12 } ?: return null
    return formatShortMonthYear(year, month)
}

/** Put before a date that is estimated rather than known: a symbol, not translated copy. */
const val ESTIMATE_MARK = "\u2248 "

/** The order's price in its currency; see [amountLabel]. */
fun priceLabel(order: Order): String = amountLabel(order.price, order.currency)

/** [amount] with [currency]'s decimals and symbol: `19.99 €`, `$19.99`, `¥1200`. */
fun amountLabel(
    amount: Double,
    currency: AppCurrency,
): String = currency.format(formatAmount(amount, currency.decimals))

/**
 * Status-aware secondary label for a row (mirrors the design JS). [estimate] stands in, marked as
 * such, for a shipped order's missing ETA.
 */
@Composable
fun dateLabel(
    order: Order,
    today: String,
    estimate: ArrivalEstimate? = null,
): String =
    when (order.status) {
        OrderStatus.SHIPPED -> {
            if (order.eta.isNotBlank()) {
                stringResource(Res.string.order_row_eta, fmtDate(order.eta))
            } else if (estimate != null) {
                stringResource(Res.string.order_row_eta_estimated, fmtDate(estimate.date))
            } else {
                stringResource(Res.string.order_row_in_transit)
            }
        }

        OrderStatus.DELAYED -> {
            if (order.delayedTo.isNotBlank()) {
                stringResource(Res.string.order_row_delayed_to, fmtDate(order.delayedTo))
            } else {
                stringResource(Res.string.order_row_delayed)
            }
        }

        OrderStatus.RECEIVED -> {
            if (order.receivedDate.isNotBlank()) {
                stringResource(Res.string.order_row_received_on, fmtDate(order.receivedDate))
            } else {
                stringResource(Res.string.order_row_received)
            }
        }

        OrderStatus.CANCELLED -> {
            stringResource(Res.string.order_row_cancelled)
        }

        OrderStatus.ORDERED -> {
            if (order.releaseDate.isNotBlank() && order.releaseDate > today) {
                stringResource(Res.string.order_row_releases, fmtDate(order.releaseDate))
            } else if (order.orderDate.isNotBlank()) {
                stringResource(Res.string.order_row_ordered_on, fmtDate(order.orderDate))
            } else {
                stringResource(Res.string.order_row_ordered)
            }
        }
    }

/**
 * The "expected arrival" date for an order, or null when it has none. Used both for ranking the
 * next-arrival hero and for the hero's subtitle. A shipped order's own ETA comes first; [estimate]
 * only fills in for a missing one.
 */
fun arrivalDate(
    order: Order,
    today: String,
    estimate: ArrivalEstimate? = null,
): String? =
    when (order.status) {
        OrderStatus.SHIPPED -> {
            order.eta.ifBlank { estimate?.date }
        }

        OrderStatus.DELAYED -> {
            order.delayedTo.ifBlank { null }
        }

        OrderStatus.ORDERED -> {
            if (order.releaseDate.isNotBlank() && order.releaseDate > today) order.releaseDate else null
        }

        else -> {
            null
        }
    }
