package uk.tsundokus.features.orders.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class AnnouncementsRequest(
    val series: List<SeriesQueryRequest>,
)

@Serializable
data class SeriesQueryRequest(
    val title: String,
    val highestVolume: Int?,
)

@Serializable
data class AnnouncementsResponse(
    val series: List<SeriesAnnouncementsResponse> = emptyList(),
)

@Serializable
data class SeriesAnnouncementsResponse(
    val title: String,
    val volumes: List<AnnouncedVolumeResponse> = emptyList(),
    val pending: Boolean = false,
)

@Serializable
data class AnnouncedVolumeResponse(
    val number: Int,
    val title: String,
    val isbn: String? = null,
    val publisher: String? = null,
    val releaseMonth: String? = null,
    val releaseYear: Int? = null,
    val price: String? = null,
    val currency: String? = null,
)
