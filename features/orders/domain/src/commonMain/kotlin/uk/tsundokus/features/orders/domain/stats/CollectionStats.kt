package uk.tsundokus.features.orders.domain.stats

import uk.tsundokus.core.domain.preferences.AppCurrency
import uk.tsundokus.features.orders.domain.dates.daysBetween
import uk.tsundokus.features.orders.domain.dates.isoFromEpochMillis
import uk.tsundokus.features.orders.domain.dates.parseIsoDate
import uk.tsundokus.features.orders.domain.models.Order
import uk.tsundokus.features.orders.domain.models.OrderStatus
import uk.tsundokus.features.orders.domain.models.ReadState
import uk.tsundokus.features.orders.domain.series.toSeries

enum class StatsPeriod {
    LAST_12_MONTHS,

    THIS_YEAR,

    ALL_TIME,
}

/** Cancelled orders are left out everywhere: they were never bought. */
data class CollectionStats(
    val pile: PileStats,
    val collection: CollectionCounts,
    /** Per currency: amounts are never converted. */
    val spend: List<CurrencySpend>,
    val topStores: List<RankedName>,
    val topPublishers: List<RankedName>,
    val delivery: DeliveryStats,
    val storeReliability: List<StoreReliability>,
) {
    val isEmpty: Boolean get() = collection.ordered == 0
}

data class PileStats(
    val unread: Int,
    val reading: Int,
    val oldestWaitingDays: Int?,
)

data class CollectionCounts(
    val ordered: Int,
    val owned: Int,
    val read: Int,
    val series: Int,
)

data class CurrencySpend(
    val currency: AppCurrency,
    val total: Double,
    val volumes: Int,
    val averagePrice: Double?,
    val onTheWay: Double,
    val buckets: List<SpendBucket>,
)

data class SpendBucket(
    val year: Int,
    val month: Int?,
    val amount: Double,
)

data class RankedName(
    val name: String,
    val count: Int,
)

/** Medians, so one parcel lost for three months doesn't make every delivery look slow. */
data class DeliveryStats(
    val medianShippingDays: Int?,
    val shippingSample: Int,
    /** Counted from the release date for a pre-order: waiting for a book to come out is not the store being slow. */
    val medianWaitDays: Int?,
    val waitSample: Int,
)

data class StoreReliability(
    val store: String,
    val orders: Int,
    val delayed: Int,
    val medianSlipDays: Int?,
) {
    val delayRate: Double get() = delayed.toDouble() / orders
}

const val MIN_ORDERS_FOR_RELIABILITY = 3
private const val TOP_COUNT = 5

fun List<Order>.toCollectionStats(
    today: String,
    period: StatsPeriod,
    ownCurrency: AppCurrency,
): CollectionStats {
    val active = filter { it.status != OrderStatus.CANCELLED }
    val owned = active.filter { it.status == OrderStatus.RECEIVED }
    val todayDate = parseIsoDate(today) ?: error("today must be an ISO date: $today")
    val buckets = bucketsFor(period, todayDate.year, todayDate.month, active)
    val inPeriod = active.filter { order -> buckets.any { it.contains(order.spendDate) } }
    return CollectionStats(
        pile = owned.toPile(today),
        collection =
            CollectionCounts(
                ordered = active.size,
                owned = owned.size,
                read = owned.count { it.readState == ReadState.READ },
                series =
                    active.toSeries().count { series ->
                        series.orders.any { it.status == OrderStatus.RECEIVED }
                    },
            ),
        spend = spendByCurrency(active, inPeriod, buckets, ownCurrency),
        topStores = inPeriod.topNames(Order::store),
        topPublishers = inPeriod.topNames(Order::publisher),
        delivery = inPeriod.toDelivery(),
        storeReliability = inPeriod.toStoreReliability(active.shippingTimes()),
    )
}

private val Order.spendDate: String
    get() = orderDate.takeIf { parseIsoDate(it) != null } ?: isoFromEpochMillis(createdAt)

private fun List<Order>.toPile(today: String): PileStats {
    val unread = filter { it.readState != ReadState.READ }
    return PileStats(
        unread = unread.size,
        reading = unread.count { it.readState == ReadState.READING },
        oldestWaitingDays =
            unread
                .filter { it.readState == ReadState.WANT }
                .mapNotNull { daysBetween(it.receivedDate, today) }
                .maxOrNull()
                ?.coerceAtLeast(0),
    )
}

private data class BucketSpan(
    val year: Int,
    val month: Int?,
) {
    fun contains(iso: String): Boolean {
        val date = parseIsoDate(iso) ?: return false
        return date.year == year && (month == null || date.month == month)
    }
}

private fun bucketsFor(
    period: StatsPeriod,
    year: Int,
    month: Int,
    orders: List<Order>,
): List<BucketSpan> =
    when (period) {
        StatsPeriod.LAST_12_MONTHS -> {
            (11 downTo 0).map { back ->
                val index = year * 12 + (month - 1) - back
                BucketSpan(index / 12, index % 12 + 1)
            }
        }

        StatsPeriod.THIS_YEAR -> {
            (1..month).map { BucketSpan(year, it) }
        }

        StatsPeriod.ALL_TIME -> {
            val years = orders.mapNotNull { parseIsoDate(it.spendDate)?.year }
            val first = years.minOrNull() ?: year
            val last = maxOf(years.maxOrNull() ?: year, year)
            (first..last).map { BucketSpan(it, null) }
        }
    }

private fun spendByCurrency(
    active: List<Order>,
    inPeriod: List<Order>,
    buckets: List<BucketSpan>,
    ownCurrency: AppCurrency,
): List<CurrencySpend> {
    val onTheWay = active.filter { it.status != OrderStatus.RECEIVED }
    return (inPeriod + onTheWay)
        .map(Order::currency)
        .distinctBy(AppCurrency::code)
        .map { currency ->
            val spent = inPeriod.filter { it.currency.code == currency.code }
            val priced = spent.filter { it.price > 0.0 }
            CurrencySpend(
                currency = currency,
                total = spent.sumOf(Order::price),
                volumes = spent.size,
                averagePrice = priced.takeIf { it.isNotEmpty() }?.let { it.sumOf(Order::price) / it.size },
                onTheWay = onTheWay.filter { it.currency.code == currency.code }.sumOf(Order::price),
                buckets =
                    buckets.map { span ->
                        SpendBucket(
                            year = span.year,
                            month = span.month,
                            amount = spent.filter { span.contains(it.spendDate) }.sumOf(Order::price),
                        )
                    },
            )
        }.sortedWith(
            compareByDescending<CurrencySpend> { it.currency.code == ownCurrency.code }
                .thenByDescending(CurrencySpend::volumes)
                .thenByDescending(CurrencySpend::onTheWay),
        )
}

/** Case- and space-insensitive, so one "amazon" among the "Amazon"s doesn't make a second store. */
private fun List<Order>.topNames(name: (Order) -> String): List<RankedName> =
    map { name(it).trim() }
        .filter(String::isNotEmpty)
        .groupBy(::nameKey)
        .map { (_, spellings) -> RankedName(spellings.mostCommon(), spellings.size) }
        .sortedWith(compareByDescending(RankedName::count).thenBy(String.CASE_INSENSITIVE_ORDER, RankedName::name))
        .take(TOP_COUNT)

private fun List<Order>.toDelivery(): DeliveryStats {
    val received = filter { it.status == OrderStatus.RECEIVED }
    val shipping = received.mapNotNull { daysBetween(it.shipDate, it.receivedDate)?.takeIf { days -> days >= 0 } }
    val waits = received.mapNotNull { it.waitDays() }
    return DeliveryStats(
        medianShippingDays = shipping.median(),
        shippingSample = shipping.size,
        medianWaitDays = waits.median(),
        waitSample = waits.size,
    )
}

private fun Order.waitDays(): Int? {
    if (parseIsoDate(orderDate) == null) return null
    val start = if (parseIsoDate(releaseDate) != null) maxOf(orderDate, releaseDate) else orderDate
    return daysBetween(start, receivedDate)?.takeIf { it >= 0 }
}

/** An order that arrived after a delay still counts as delayed. */
private fun List<Order>.toStoreReliability(shippingTimes: ShippingTimes): List<StoreReliability> =
    filter { it.store.isNotBlank() && (it.status == OrderStatus.RECEIVED || it.wasDelayed) }
        .groupBy { nameKey(it.store) }
        .values
        .filter { it.size >= MIN_ORDERS_FOR_RELIABILITY }
        .map { orders ->
            val delayed = orders.filter(Order::wasDelayed)
            StoreReliability(
                store = orders.map { it.store.trim() }.mostCommon(),
                orders = orders.size,
                delayed = delayed.size,
                medianSlipDays = delayed.mapNotNull { it.slipDays(shippingTimes) }.median(),
            )
        }.sortedWith(
            compareByDescending(StoreReliability::delayRate)
                .thenByDescending(StoreReliability::orders)
                .thenBy(String.CASE_INSENSITIVE_ORDER, StoreReliability::store),
        ).take(TOP_COUNT)

private val Order.wasDelayed: Boolean
    get() = status == OrderStatus.DELAYED || delayedTo.isNotBlank()

private fun Order.slipDays(shippingTimes: ShippingTimes): Int? {
    val promised = eta.ifBlank { shippingTimes.expectedArrival(this)?.date ?: releaseDate }
    return daysBetween(promised, delayedTo)?.takeIf { it > 0 }
}

internal fun nameKey(name: String): String = name.lowercase().filterNot(Char::isWhitespace)

private fun List<String>.mostCommon(): String =
    groupingBy { it }
        .eachCount()
        .maxBy { it.value }
        .key

internal fun List<Int>.median(): Int? {
    if (isEmpty()) return null
    val sorted = sorted()
    val middle = size / 2
    return if (size % 2 == 1) sorted[middle] else (sorted[middle - 1] + sorted[middle] + 1) / 2
}
