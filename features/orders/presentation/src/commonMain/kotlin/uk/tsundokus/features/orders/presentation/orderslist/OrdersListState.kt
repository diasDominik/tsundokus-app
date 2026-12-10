package uk.tsundokus.features.orders.presentation.orderslist

import androidx.compose.runtime.Stable
import uk.tsundokus.features.orders.domain.models.Order
import uk.tsundokus.features.orders.domain.models.OrderSort
import uk.tsundokus.features.orders.domain.models.OrderStatus
import uk.tsundokus.features.orders.domain.models.SortDirection
import uk.tsundokus.features.orders.domain.stats.ArrivalEstimate

@Stable
data class OrdersListState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val allOrders: List<Order> = emptyList(),
    val displayed: List<Order> = emptyList(),
    val searchQuery: String = "",
    val sort: OrderSort = OrderSort.RECENT,
    val sortDirection: SortDirection = OrderSort.RECENT.defaultDirection,
    val statusFilter: OrderStatus? = null,
    val estimates: Map<String, ArrivalEstimate> = emptyMap(),
    val grouped: Map<OrderStatus, List<Order>> = emptyMap(),
    val selectedOrderId: String? = null,
    val counts: Map<OrderStatus?, Int> = emptyMap(),
    val pendingSyncCount: Int = 0,
    val lastSyncedAt: Long? = null,
    val picked: Set<String>? = null,
) {
    val isPicking: Boolean get() = picked != null

    val selectedOrder: Order?
        get() = allOrders.firstOrNull { it.id == selectedOrderId }

    // An empty list means something different when narrowed, so the empty state reads this.
    val isFiltered: Boolean
        get() = searchQuery.isNotBlank() || statusFilter != null
}
