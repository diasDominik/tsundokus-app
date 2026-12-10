package uk.tsundokus.features.orders.presentation.comingup

import uk.tsundokus.features.orders.domain.announcements.AnnouncedVolume
import uk.tsundokus.features.orders.domain.announcements.upcomingVolumes
import uk.tsundokus.features.orders.domain.models.Order
import uk.tsundokus.features.orders.domain.models.OrderStatus
import uk.tsundokus.features.orders.domain.series.toSeries
import kotlin.test.Test
import kotlin.test.assertEquals

class ComingUpGroupsTest {
    @Test
    fun `volumes are grouped by month and anything gone by is out already`() {
        val series =
            listOf(
                Order(id = "1", title = "One Piece", volume = "110", status = OrderStatus.RECEIVED),
            ).toSeries()
        val announced =
            listOf(
                AnnouncedVolume("onepiece", 111, "t", releaseYear = 2025),
                AnnouncedVolume("onepiece", 112, "t", releaseMonth = "2026-11"),
                AnnouncedVolume("onepiece", 113, "t", releaseMonth = "2026-12"),
                AnnouncedVolume("onepiece", 114, "t", releaseMonth = "2027-02"),
                AnnouncedVolume("onepiece", 115, "t", releaseMonth = "2027-02"),
            )

        val groups = comingUpGroups(upcomingVolumes(series, announced), currentMonth = "2026-12")

        assertEquals(
            listOf(null to listOf(111, 112), "2026-12" to listOf(113), "2027-02" to listOf(114, 115)),
            groups.map { group -> group.month to group.volumes.map { it.volume.number } },
        )
    }
}
