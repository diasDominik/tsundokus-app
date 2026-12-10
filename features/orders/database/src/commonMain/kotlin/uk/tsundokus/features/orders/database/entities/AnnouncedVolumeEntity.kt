package uk.tsundokus.features.orders.database.entities

import androidx.room3.Entity

@Entity(tableName = "announced_volumes", primaryKeys = ["seriesKey", "number"])
data class AnnouncedVolumeEntity(
    val seriesKey: String,
    val number: Int,
    val title: String,
    val isbn: String?,
    val publisher: String?,
    val releaseMonth: String?,
    val releaseYear: Int?,
    val price: Double?,
    val currency: String?,
    val notifyOn: String?,
)

// Kept apart from the volumes so a series with none announced still counts as checked, and a volume
// announced for it later is news.
@Entity(tableName = "announcement_checks", primaryKeys = ["seriesKey"])
data class AnnouncementCheckEntity(
    val seriesKey: String,
    val checkedAt: Long,
)
