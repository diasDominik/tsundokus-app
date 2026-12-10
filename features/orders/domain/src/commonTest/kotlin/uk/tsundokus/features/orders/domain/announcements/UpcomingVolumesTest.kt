package uk.tsundokus.features.orders.domain.announcements

import uk.tsundokus.features.orders.domain.models.Order
import uk.tsundokus.features.orders.domain.models.OrderStatus
import uk.tsundokus.features.orders.domain.series.toSeries
import kotlin.test.Test
import kotlin.test.assertEquals

private fun order(
    title: String,
    volume: String = "",
) = Order(id = "$title $volume", title = title, volume = volume, status = OrderStatus.RECEIVED)

private fun announced(
    key: String,
    number: Int,
    month: String? = null,
    notifyOn: String? = null,
) = AnnouncedVolume(
    seriesKey = key,
    number = number,
    title = "$key $number",
    releaseMonth = month,
    notifyOn = notifyOn,
)

class UpcomingVolumesTest {
    @Test
    fun `numbered series are asked about from their highest volume and one-shots not at all`() {
        val series = listOf(order("One Piece", "112"), order("One Piece", "113"), order("Look Back")).toSeries()

        assertEquals(listOf(SeriesQuery("One Piece", 113)), series.announcementQueries())
    }

    @Test
    fun `only volumes after the highest one the user has are upcoming`() {
        val series = listOf(order("One Piece", "114")).toSeries()

        val upcoming = upcomingVolumes(series, listOf(announced("onepiece", 114), announced("onepiece", 115)))

        assertEquals(listOf(115), upcoming.map { it.volume.number })
    }

    @Test
    fun `volumes of series the user no longer has are left out`() {
        val series = listOf(order("One Piece", "113")).toSeries()

        assertEquals(emptyList(), upcomingVolumes(series, listOf(announced("berserk", 43))))
    }

    @Test
    fun `volumes that are out come first then by month`() {
        val series = listOf(order("One Piece", "113"), order("Frieren", "13")).toSeries()

        val upcoming =
            upcomingVolumes(
                series,
                listOf(
                    announced("onepiece", 115, "2027-06"),
                    announced("onepiece", 114, "2027-02"),
                    announced("frieren", 14),
                ),
            )

        assertEquals(
            listOf("frieren" to 14, "onepiece" to 114, "onepiece" to 115),
            upcoming.map {
                it.series.key to
                    it.volume.number
            },
        )
    }

    @Test
    fun `a series checked for the first time brings no news`() {
        val merged =
            mergeAnnouncements(
                emptyList(),
                listOf(announced("onepiece", 114)),
                checkedBefore = false,
                notifyOn = "2026-12-11",
            )

        assertEquals(listOf(null), merged.map { it.notifyOn })
    }

    @Test
    fun `a new volume of a series checked before is news and one seen before keeps its date`() {
        val previous = listOf(announced("onepiece", 114, notifyOn = "2026-11-02"))
        val fetched = listOf(announced("onepiece", 114), announced("onepiece", 115))

        val merged = mergeAnnouncements(previous, fetched, checkedBefore = true, notifyOn = "2026-12-11")

        assertEquals(listOf("2026-11-02", "2026-12-11"), merged.map { it.notifyOn })
    }
}
