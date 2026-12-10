package uk.tsundokus.features.orders.domain.order

import uk.tsundokus.features.orders.domain.models.Order

data class OrderSync(
    val serverTime: Long,
    val changed: List<Order>,
    val deletedIds: List<String>,
)
