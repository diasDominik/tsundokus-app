package uk.tsundokus.features.orders.domain.series

import uk.tsundokus.core.domain.preferences.AppCurrency
import uk.tsundokus.features.orders.domain.models.Order
import uk.tsundokus.features.orders.domain.models.OrderStatus
import uk.tsundokus.features.orders.domain.models.matchesQuery

enum class VolumeState {
    RECEIVED,

    ON_THE_WAY,
}

data class SeriesVolume(
    val number: Int,
    val state: VolumeState,
    val orders: List<Order>,
) {
    val latestOrder: Order get() = orders.maxBy(Order::createdAt)
}

/**
 * Series are not stored: orders whose titles match ([key]) are one series, so a wrong grouping is fixed by
 * editing a title.
 */
data class Series(
    val key: String,
    val title: String,
    val orders: List<Order>,
    val volumes: List<SeriesVolume>,
    val extras: List<Order>,
) {
    val latest: Order get() = orders.maxBy(Order::createdAt)

    val author: String get() = latest.author
    val publisher: String get() = latest.publisher

    val details: SeriesDetails get() = detailsOf(orders)

    val isOneShot: Boolean get() = volumes.isEmpty()

    val status: OrderStatus
        get() = OrderStatus.groupOrder.first { status -> orders.any { it.status == status } }

    val receivedCount: Int get() = volumes.count { it.state == VolumeState.RECEIVED }
    val onTheWayCount: Int get() = volumes.count { it.state == VolumeState.ON_THE_WAY }

    /** Starts at volume 1 (or 0, for a prologue volume), whichever volume the user began with. */
    val volumeRange: IntRange
        get() {
            if (volumes.isEmpty()) return IntRange.EMPTY
            // Sorted by number, so the ends of the list are the ends of the range.
            return minOf(1, volumes.first().number)..volumes.last().number
        }

    val missing: List<Int>
        get() {
            val numbers = volumes.map(SeriesVolume::number).toSet()
            return volumeRange.filterNot { it in numbers }
        }

    val nextVolume: Int? get() = volumes.maxOfOrNull(SeriesVolume::number)?.plus(1)

    val lastActivity: Long get() = orders.maxOf(Order::createdAt)

    val coverIsbn: String?
        get() =
            volumes
                .sortedByDescending(SeriesVolume::number)
                .firstNotNullOfOrNull { volume -> volume.orders.firstOrNull { it.hasCover }?.isbn }
                ?: orders.firstOrNull { it.hasCover }?.isbn

    val nextVolumeLabel: String? get() = nextVolume?.let(::volumeLabel)

    fun volumeLabel(number: Int): String {
        val field = volumes.lastOrNull()?.latestOrder?.volume ?: return number.toString()
        val match = VolumeNumber.NUMBER.findAll(field).lastOrNull() ?: return number.toString()
        return field.replaceRange(match.range, number.toString())
    }

    fun matchesQuery(query: String): Boolean =
        title.contains(query.trim(), ignoreCase = true) || orders.any { it.matchesQuery(query) }
}

fun seriesKey(title: String): String = title.lowercase().filter(Char::isLetterOrDigit)

/** Cancelled orders are left out: they are not part of the collection. */
fun List<Order>.toSeries(): List<Series> =
    filter { it.status != OrderStatus.CANCELLED }
        .map { order -> order to VolumeNumber.parse(order) }
        .groupBy { (_, volume) -> seriesKey(volume.title) }
        .filterKeys(String::isNotEmpty)
        .map { (key, entries) ->
            Series(
                key = key,
                // The spelling used most, so one typo doesn't rename the series.
                title =
                    entries
                        .groupingBy { (_, volume) -> volume.title }
                        .eachCount()
                        .maxBy { it.value }
                        .key,
                orders = entries.map { (order, _) -> order },
                volumes =
                    entries
                        .mapNotNull { (order, volume) -> volume.number?.let { it to order } }
                        .groupBy({ (number, _) -> number }, { (_, order) -> order })
                        .map { (number, orders) -> SeriesVolume(number, volumeState(orders), orders) }
                        .sortedBy(SeriesVolume::number),
                extras = entries.filter { (_, volume) -> volume.number == null }.map { (order, _) -> order },
            )
        }

private fun volumeState(orders: List<Order>): VolumeState =
    if (orders.any { it.status == OrderStatus.RECEIVED }) VolumeState.RECEIVED else VolumeState.ON_THE_WAY

/** [price] and [currency] come from the same order, or a price would be read in the wrong currency. */
data class SeriesDetails(
    val author: String,
    val publisher: String,
    val store: String,
    val price: Double?,
    val currency: AppCurrency,
)

/**
 * The details of the series [title] belongs to, or null when no order is part of it. Cancelled orders
 * count here, unlike in [toSeries]: they are the last resort, but they still name the right publisher.
 *
 * An order with the very same title always matches, even if the [isbn] would read its number otherwise:
 * "Fahrenheit 451" without an ISBN parses as volume 451, but is still that order's title.
 */
fun List<Order>.seriesDetailsFor(
    title: String,
    isbn: String,
): SeriesDetails? {
    val wholeKey = seriesKey(title)
    val key = seriesKey(VolumeNumber.parse(Order(id = "", title = title, isbn = isbn)).title)
    if (key.isEmpty()) return null
    val sameSeries =
        filter { order -> seriesKey(VolumeNumber.parse(order).title) == key || seriesKey(order.title) == wholeKey }
    return if (sameSeries.isEmpty()) null else detailsOf(sameSeries)
}

private fun detailsOf(orders: List<Order>): SeriesDetails {
    val newestFirst =
        orders.sortedWith(
            compareBy<Order> { it.status == OrderStatus.CANCELLED }.thenByDescending(Order::createdAt),
        )

    fun newestOf(field: (Order) -> String): String =
        newestFirst.map(field).firstOrNull(String::isNotBlank).orEmpty()

    val priced = newestFirst.firstOrNull { it.price > 0.0 }
    return SeriesDetails(
        author = newestOf(Order::author),
        publisher = newestOf(Order::publisher),
        store = newestOf(Order::store),
        price = priced?.price,
        currency = (priced ?: newestFirst.first()).currency,
    )
}
