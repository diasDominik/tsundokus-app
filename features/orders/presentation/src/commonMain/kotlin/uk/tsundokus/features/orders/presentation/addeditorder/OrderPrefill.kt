package uk.tsundokus.features.orders.presentation.addeditorder

import kotlinx.serialization.Serializable

// Part of the `AddOrder` route, so it survives process death.
@Serializable
data class OrderPrefill(
    val title: String = "",
    val author: String = "",
    val publisher: String = "",
    val store: String = "",
    val volume: String = "",
    val currencyCode: String = "",
    val price: String = "",
    val isbn: String = "",
)
