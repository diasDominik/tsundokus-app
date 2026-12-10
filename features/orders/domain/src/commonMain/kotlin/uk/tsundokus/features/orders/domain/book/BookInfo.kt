package uk.tsundokus.features.orders.domain.book

import uk.tsundokus.core.domain.preferences.AppCurrency

data class BookInfo(
    val isbn: String,
    val title: String? = null,
    val author: String? = null,
    val publisher: String? = null,
    val volume: String? = null,
    val releaseDate: String? = null,
    val hasCover: Boolean = false,
    val price: Double? = null,
    val currency: AppCurrency? = null,
)
