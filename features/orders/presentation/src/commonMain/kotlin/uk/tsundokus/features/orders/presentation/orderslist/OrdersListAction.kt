package uk.tsundokus.features.orders.presentation.orderslist

import uk.tsundokus.features.orders.domain.models.OrderChange
import uk.tsundokus.features.orders.domain.models.OrderSort
import uk.tsundokus.features.orders.domain.models.OrderStatus

sealed interface OrdersListAction {
    data class OnSearchQueryChange(val query: String) : OrdersListAction

    data class OnSortSelected(val sort: OrderSort) : OrdersListAction

    data object OnRefresh : OrdersListAction

    data class OnStatusFilterSelected(val status: OrderStatus?) : OrdersListAction

    data class OnOrderSelected(val orderId: String) : OrdersListAction

    /** "Selected" is the order in the detail pane; these are the picked ones, which is why they say so. */
    data class OnTogglePicked(val orderId: String) : OrdersListAction

    data object OnPickAllShown : OrdersListAction

    data object OnStopPicking : OrdersListAction

    data class OnChangePicked(val change: OrderChange) : OrdersListAction

    data object OnDeletePicked : OrdersListAction

    data object OnUndo : OrdersListAction
}
