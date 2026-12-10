package uk.tsundokus.features.orders.data.announcements

import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single
import uk.tsundokus.core.data.networking.post
import uk.tsundokus.core.domain.preferences.AppCurrency
import uk.tsundokus.core.domain.util.DataError
import uk.tsundokus.core.domain.util.Result
import uk.tsundokus.features.orders.data.dto.AnnouncedVolumeResponse
import uk.tsundokus.features.orders.data.dto.AnnouncementsRequest
import uk.tsundokus.features.orders.data.dto.AnnouncementsResponse
import uk.tsundokus.features.orders.data.dto.SeriesQueryRequest
import uk.tsundokus.features.orders.database.TsundokuDatabase
import uk.tsundokus.features.orders.database.entities.AnnouncedVolumeEntity
import uk.tsundokus.features.orders.database.entities.AnnouncementCheckEntity
import uk.tsundokus.features.orders.domain.announcements.AnnouncedVolume
import uk.tsundokus.features.orders.domain.announcements.AnnouncementRepository
import uk.tsundokus.features.orders.domain.announcements.SeriesQuery
import uk.tsundokus.features.orders.domain.announcements.mergeAnnouncements
import uk.tsundokus.features.orders.domain.dates.nowEpochMillis
import uk.tsundokus.features.orders.domain.series.seriesKey

// Kept on the device so the series screens and reminders work offline. Asking again on every start is
// cheap: the server answers from its own DNB cache.
@Single(binds = [AnnouncementRepository::class])
class OfflineFirstAnnouncementRepository(
    private val httpClient: HttpClient,
    private val database: TsundokuDatabase,
) : AnnouncementRepository {
    private val dao get() = database.announcementDao

    override fun announcements(): Flow<List<AnnouncedVolume>> =
        dao.observeAll().map { rows -> rows.map(AnnouncedVolumeEntity::toDomain) }

    override suspend fun refresh(
        series: List<SeriesQuery>,
        notifyOn: String,
    ): Result<Boolean, DataError.Remote> {
        if (series.isEmpty()) return Result.Success(false)
        val request = AnnouncementsRequest(series.map { SeriesQueryRequest(it.title, it.highestVolume) })
        val answer =
            when (
                val result =
                    httpClient.post<AnnouncementsRequest, AnnouncementsResponse>(
                        "/api/announcements",
                        request,
                    )
            ) {
                is Result.Failure -> return result
                is Result.Success -> result.data
            }
        val checkedAt = nowEpochMillis()
        for (answered in answer.series.filterNot { it.pending }) {
            val key = seriesKey(answered.title)
            if (key.isEmpty()) continue
            val merged =
                mergeAnnouncements(
                    previous = dao.volumesOf(key).map(AnnouncedVolumeEntity::toDomain),
                    fetched = answered.volumes.map { it.toDomain(key) },
                    checkedBefore = dao.wasChecked(key),
                    notifyOn = notifyOn,
                )
            dao.replaceSeries(AnnouncementCheckEntity(key, checkedAt), merged.map(AnnouncedVolume::toEntity))
        }
        return Result.Success(answer.series.any { it.pending })
    }
}

private fun AnnouncedVolumeResponse.toDomain(seriesKey: String): AnnouncedVolume {
    val amount = price?.toDoubleOrNull()?.takeIf { it > 0 && !currency.isNullOrBlank() }
    return AnnouncedVolume(
        seriesKey = seriesKey,
        number = number,
        title = title,
        isbn = isbn?.takeIf(String::isNotBlank),
        publisher = publisher?.takeIf(String::isNotBlank),
        releaseMonth = releaseMonth?.takeIf { MONTH.matches(it) },
        releaseYear = releaseYear,
        price = amount,
        currency = amount?.let { AppCurrency.fromCode(currency) },
    )
}

private val MONTH = Regex("""\d{4}-\d{2}""")

private fun AnnouncedVolumeEntity.toDomain() =
    AnnouncedVolume(
        seriesKey = seriesKey,
        number = number,
        title = title,
        isbn = isbn,
        publisher = publisher,
        releaseMonth = releaseMonth,
        releaseYear = releaseYear,
        price = price,
        currency = currency?.let(AppCurrency::fromCode),
        notifyOn = notifyOn,
    )

private fun AnnouncedVolume.toEntity() =
    AnnouncedVolumeEntity(
        seriesKey = seriesKey,
        number = number,
        title = title,
        isbn = isbn,
        publisher = publisher,
        releaseMonth = releaseMonth,
        releaseYear = releaseYear,
        price = price.takeIf { currency != null },
        currency = currency?.code?.takeIf { price != null },
        notifyOn = notifyOn,
    )
