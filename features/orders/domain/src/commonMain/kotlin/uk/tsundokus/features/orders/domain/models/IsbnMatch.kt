package uk.tsundokus.features.orders.domain.models

sealed interface IsbnMatch {
    data class Receivable(val order: Order) : IsbnMatch

    data class Ambiguous(val orders: List<Order>) : IsbnMatch

    data class AlreadyReceived(val order: Order) : IsbnMatch

    /** [candidates]: open orders with no ISBN yet, from before ISBNs were recorded. */
    data class NoMatch(val candidates: List<Order>) : IsbnMatch

    companion object {
        private val OPEN_STATUSES = setOf(OrderStatus.ORDERED, OrderStatus.SHIPPED, OrderStatus.DELAYED)

        fun forIsbn(
            isbn: String,
            orders: List<Order>,
        ): IsbnMatch {
            val withIsbn = orders.filter { it.isbn == isbn }
            val open = withIsbn.filter { it.status in OPEN_STATUSES }
            return when {
                open.size == 1 -> {
                    Receivable(open.single())
                }

                open.size > 1 -> {
                    Ambiguous(open.sortedBy(Order::createdAt))
                }

                withIsbn.isNotEmpty() -> {
                    AlreadyReceived(withIsbn.maxBy(Order::createdAt))
                }

                else -> {
                    NoMatch(
                        orders.filter { it.isbn.isBlank() && it.status in OPEN_STATUSES }.sortedBy(Order::title),
                    )
                }
            }
        }
    }
}
