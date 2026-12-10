package uk.tsundokus.features.orders.presentation.reminders

import uk.tsundokus.core.domain.preferences.ReminderCategory
import uk.tsundokus.core.domain.preferences.ReminderSettings
import uk.tsundokus.features.orders.domain.announcements.AnnouncedVolume
import uk.tsundokus.features.orders.domain.announcements.UpcomingVolume
import uk.tsundokus.features.orders.domain.announcements.upcomingVolumes
import uk.tsundokus.features.orders.domain.dates.isoPlusDays
import uk.tsundokus.features.orders.domain.dates.parseIsoDate
import uk.tsundokus.features.orders.domain.models.Order
import uk.tsundokus.features.orders.domain.models.OrderStatus
import uk.tsundokus.features.orders.domain.series.toSeries
import uk.tsundokus.features.orders.domain.stats.ShippingTimes
import uk.tsundokus.features.orders.domain.stats.shippingTimes

data class PlannedReminder(
    /** Stable per order and kind, so rescheduling replaces rather than duplicates. */
    val id: String,
    val orderId: String,
    val kind: ReminderCategory,
    val date: String,
    val orderLabel: String,
    val expectedDate: String,
    val isEstimate: Boolean = false,
    val seriesKey: String = "",
    val volumeNumber: Int = 0,
    val releaseMonth: String = "",
)

/** How long after the expected date an order counts as overdue: a day or two late is normal post. */
internal const val OVERDUE_AFTER_DAYS = 3

/** iOS keeps at most 64 pending notifications per app; the soonest 50 leave room to spare. */
internal const val MAX_REMINDERS = 50

private val STILL_COMING = setOf(OrderStatus.ORDERED, OrderStatus.SHIPPED, OrderStatus.DELAYED)

/**
 * Pure, so it runs on every change and the scheduler is only touched when the answer changes. [todayUtc] is
 * UTC, not the device's date, which can be a day either side: so yesterday's reminders are kept too, and the
 * platform scheduler skips any whose moment has passed.
 */
fun plannedReminders(
    orders: List<Order>,
    settings: ReminderSettings,
    todayUtc: String,
    announced: List<AnnouncedVolume> = emptyList(),
): List<PlannedReminder> {
    if (!settings.enabled) return emptyList()
    val earliest = isoPlusDays(todayUtc, -1) ?: todayUtc
    val shippingTimes = orders.shippingTimes()
    val forOrders =
        orders
            .filter { it.status in STILL_COMING }
            .flatMap { order -> remindersFor(order, settings, shippingTimes) }
    val forAnnounced = upcomingVolumes(orders.toSeries(), announced).flatMap { remindersFor(it, settings) }
    return (forOrders + forAnnounced)
        .filter { it.date >= earliest }
        .sortedWith(compareBy(PlannedReminder::date, PlannedReminder::id))
        .take(MAX_REMINDERS)
}

private fun remindersFor(
    order: Order,
    settings: ReminderSettings,
    shippingTimes: ShippingTimes,
): List<PlannedReminder> {
    val label = listOf(order.title, order.volume).filter(String::isNotBlank).joinToString(" ")
    val estimate = shippingTimes.estimateFor(order)
    val expected =
        if (order.status == OrderStatus.DELAYED &&
            order.delayedTo.isNotBlank()
        ) {
            order.delayedTo
        } else {
            order.eta.ifBlank { estimate?.date.orEmpty() }
        }
    return listOfNotNull(
        isoPlusDays(expected, OVERDUE_AFTER_DAYS)
            ?.takeIf { settings.isOn(ReminderCategory.OVERDUE) }
            ?.let { date ->
                PlannedReminder(
                    id = "overdue-${order.id}",
                    orderId = order.id,
                    kind = ReminderCategory.OVERDUE,
                    date = date,
                    orderLabel = label,
                    expectedDate = expected,
                    isEstimate = estimate != null,
                )
            },
        order.delayedTo
            .takeIf {
                settings.isOn(ReminderCategory.DELAYED_DATE_REACHED) && order.status == OrderStatus.DELAYED &&
                    parseIsoDate(it) != null
            }?.let { date ->
                PlannedReminder(
                    "delayed-${order.id}",
                    order.id,
                    ReminderCategory.DELAYED_DATE_REACHED,
                    date,
                    label,
                    date,
                )
            },
    )
}

// When the news would come on or after the 1st, the reminder on the 1st says it all.
private fun remindersFor(
    upcoming: UpcomingVolume,
    settings: ReminderSettings,
): List<PlannedReminder> {
    val (series, volume) = upcoming
    val monthStart = volume.releaseMonthStart?.takeIf { parseIsoDate(it) != null }

    fun reminder(
        kind: ReminderCategory,
        prefix: String,
        date: String,
    ) = PlannedReminder(
        id = "$prefix-${series.key}-${volume.number}",
        orderId = "",
        kind = kind,
        date = date,
        orderLabel = series.title,
        expectedDate = monthStart.orEmpty(),
        seriesKey = series.key,
        volumeNumber = volume.number,
        releaseMonth = volume.releaseMonth.orEmpty(),
    )
    return listOfNotNull(
        volume.notifyOn
            ?.takeIf {
                settings.isOn(ReminderCategory.NEW_VOLUME_ANNOUNCED) &&
                    (monthStart == null || it < monthStart)
            }?.let { reminder(ReminderCategory.NEW_VOLUME_ANNOUNCED, "announced", it) },
        monthStart
            ?.takeIf { settings.isOn(ReminderCategory.OUT_THIS_MONTH) }
            ?.let { reminder(ReminderCategory.OUT_THIS_MONTH, "out", it) },
    )
}
