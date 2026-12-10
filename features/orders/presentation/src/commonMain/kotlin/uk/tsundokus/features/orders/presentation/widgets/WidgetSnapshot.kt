package uk.tsundokus.features.orders.presentation.widgets

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import uk.tsundokus.features.orders.domain.dates.daysBetween
import uk.tsundokus.features.orders.domain.models.Order
import uk.tsundokus.features.orders.domain.models.OrderStatus
import uk.tsundokus.features.orders.domain.models.ReadState
import uk.tsundokus.features.orders.domain.stats.shippingTimes
import uk.tsundokus.features.orders.presentation.components.arrivalDate

// Widgets run without the app (no DI, no database), so the app works this out and hands it over.
@Serializable
data class WidgetSnapshot(
    val signedIn: Boolean = false,
    val arrivals: List<WidgetArrival> = emptyList(),
    val unread: Int = 0,
    val reading: Int = 0,
    val oldestUnreadSince: String? = null,
    val pile: List<WidgetPileBook> = emptyList(),
) {
    fun arrivalsOn(today: String): List<WidgetArrival> =
        arrivals.filter { it.status != OrderStatus.ORDERED.name || it.date >= today }

    fun oldestWaitingDays(today: String): Int? =
        oldestUnreadSince?.let { daysBetween(it, today) }?.coerceAtLeast(0)

    fun encode(): String = snapshotJson.encodeToString(this)

    companion object {
        val SignedOut = WidgetSnapshot()

        fun decodeOrSignedOut(text: String?): WidgetSnapshot =
            text?.let { runCatching { snapshotJson.decodeFromString<WidgetSnapshot>(it) }.getOrNull() }
                ?: SignedOut
    }
}

@Serializable
data class WidgetArrival(
    val id: String,
    val title: String,
    val volume: String,
    val date: String,
    val status: String,
    val estimated: Boolean = false,
)

/**
 * How many arrivals the snapshot keeps. More than anyone scrolls through on a widget; the bound is
 * there because a lazy list on Android 12+ sends all its rows to the launcher in one Binder
 * transaction (about 1 MB), and fifty rows of text are a small fraction of that.
 */
private const val MAX_ARRIVALS = 50

/**
 * The snapshot's JSON is also read by the iOS widget, in Swift, so it is a contract: every field is
 * always written, defaults included, and a test pins the exact shape. Unknown keys are ignored so a
 * newer app's file still reads in an older widget, and the other way round.
 */
private val snapshotJson =
    Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

fun List<Order>.toWidgetSnapshot(today: String): WidgetSnapshot {
    val active = filter { it.status != OrderStatus.CANCELLED }
    val pile = active.filter { it.status == OrderStatus.RECEIVED && it.readState != ReadState.READ }
    val shippingTimes = shippingTimes()
    return WidgetSnapshot(
        signedIn = true,
        arrivals =
            active
                .mapNotNull { order ->
                    val estimate = shippingTimes.estimateFor(order)
                    arrivalDate(order, today, estimate)?.let { date ->
                        WidgetArrival(
                            id = order.id,
                            title = order.title,
                            volume = order.volume,
                            date = date,
                            status = order.status.name,
                            estimated = estimate != null,
                        )
                    }
                }.sortedWith(compareBy<WidgetArrival> { it.date }.thenBy { it.title.lowercase() })
                .take(MAX_ARRIVALS),
        unread = pile.size,
        reading = pile.count { it.readState == ReadState.READING },
        oldestUnreadSince =
            pile
                .filter { it.readState == ReadState.WANT && it.receivedDate.isNotBlank() }
                .minOfOrNull { it.receivedDate },
        // Undated ones at the bottom: whenever they came, it was before dates were kept.
        pile =
            pile
                .sortedWith(compareBy<Order> { it.receivedDate }.thenBy { it.createdAt })
                .map { WidgetPileBook(it.id, it.receivedDate, it.readState == ReadState.READING) },
    )
}
