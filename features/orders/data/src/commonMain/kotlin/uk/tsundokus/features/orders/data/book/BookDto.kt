package uk.tsundokus.features.orders.data.book

import kotlinx.serialization.Serializable

@Serializable
data class BookDto(
    val isbn: String,
    val title: String? = null,
    val author: String? = null,
    val publisher: String? = null,
    val volume: String? = null,
    val releaseDate: String? = null,
    val hasCover: Boolean = false,
    /** A decimal string, "7.50"; in [currency] (ISO 4217). Both or neither. */
    val price: String? = null,
    val currency: String? = null,
)
