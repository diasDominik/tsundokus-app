package uk.tsundokus.features.orders.domain.models

enum class OrderStatus {
    ORDERED,
    SHIPPED,
    DELAYED,
    RECEIVED,
    CANCELLED,
    ;

    companion object {
        fun fromName(name: String?): OrderStatus = entries.firstOrNull { it.name == name } ?: ORDERED

        val groupOrder: List<OrderStatus> = listOf(DELAYED, SHIPPED, ORDERED, RECEIVED, CANCELLED)
    }
}
