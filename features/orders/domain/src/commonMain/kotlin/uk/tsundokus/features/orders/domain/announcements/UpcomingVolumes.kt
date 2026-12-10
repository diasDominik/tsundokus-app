package uk.tsundokus.features.orders.domain.announcements

import uk.tsundokus.features.orders.domain.series.Series

data class UpcomingVolume(
    val series: Series,
    val volume: AnnouncedVolume,
)

// One-shots are left out: a title search for them would find other books.
fun List<Series>.announcementQueries(): List<SeriesQuery> =
    filterNot(Series::isOneShot)
        .map { SeriesQuery(title = it.title, highestVolume = it.volumes.last().number) }
        .sortedBy(SeriesQuery::title)

fun upcomingVolumes(
    series: List<Series>,
    announced: List<AnnouncedVolume>,
): List<UpcomingVolume> {
    val byKey = series.filterNot(Series::isOneShot).associateBy(Series::key)
    return announced
        .mapNotNull { volume ->
            val owner = byKey[volume.seriesKey] ?: return@mapNotNull null
            UpcomingVolume(owner, volume).takeIf { volume.number > owner.volumes.last().number }
        }.sortedWith(
            compareBy<UpcomingVolume, String?>(nullsFirst()) { it.volume.releaseMonth }
                .thenBy { it.series.title.lowercase() }
                .thenBy { it.volume.number },
        )
}

fun mergeAnnouncements(
    previous: List<AnnouncedVolume>,
    fetched: List<AnnouncedVolume>,
    checkedBefore: Boolean,
    notifyOn: String,
): List<AnnouncedVolume> {
    val known = previous.associateBy(AnnouncedVolume::number)
    return fetched.map { volume ->
        val before = known[volume.number]
        volume.copy(
            notifyOn =
                when {
                    before != null -> before.notifyOn
                    checkedBefore -> notifyOn
                    else -> null
                },
        )
    }
}
