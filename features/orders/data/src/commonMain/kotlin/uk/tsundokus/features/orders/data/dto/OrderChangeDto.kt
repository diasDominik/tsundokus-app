package uk.tsundokus.features.orders.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class OrderChangeDto(
    val type: String,
    val order: OrderDto? = null,
    val id: String? = null,
    val serverTime: Long,
)
