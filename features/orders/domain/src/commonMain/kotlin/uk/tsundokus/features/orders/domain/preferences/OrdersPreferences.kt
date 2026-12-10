package uk.tsundokus.features.orders.domain.preferences

import kotlinx.coroutines.flow.Flow
import uk.tsundokus.features.orders.domain.models.OrderSort
import uk.tsundokus.features.orders.domain.models.SortDirection

/**
 * The search query and status filter deliberately don't live here: restoring one on launch would look like
 * missing data.
 */
interface OrdersPreferences {
    fun sort(): Flow<OrderSortPreference>

    suspend fun setSort(preference: OrderSortPreference)
}

data class OrderSortPreference(
    val sort: OrderSort = OrderSort.RECENT,
    val direction: SortDirection = OrderSort.RECENT.defaultDirection,
)
