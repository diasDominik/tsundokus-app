package uk.tsundokus.features.orders.domain.announcements

import kotlinx.coroutines.flow.Flow
import uk.tsundokus.core.domain.preferences.AppCurrency
import uk.tsundokus.core.domain.util.DataError
import uk.tsundokus.core.domain.util.Result

/** A volume the DNB has already catalogued from the book itself has only [releaseYear]: it is out. */
data class AnnouncedVolume(
    val seriesKey: String,
    val number: Int,
    val title: String,
    val isbn: String? = null,
    val publisher: String? = null,
    val releaseMonth: String? = null,
    val releaseYear: Int? = null,
    val price: Double? = null,
    val currency: AppCurrency? = null,
    // Null for a volume already announced at its series' first check: that is not news, and a new user
    // would get a reminder for every series.
    val notifyOn: String? = null,
) {
    val releaseMonthStart: String? get() = releaseMonth?.let { "$it-01" }
}

data class SeriesQuery(
    val title: String,
    val highestVolume: Int,
)

interface AnnouncementRepository {
    fun announcements(): Flow<List<AnnouncedVolume>>

    /** Succeeds with whether the server was still searching some series; those keep what they had. */
    suspend fun refresh(
        series: List<SeriesQuery>,
        notifyOn: String,
    ): Result<Boolean, DataError.Remote>
}
