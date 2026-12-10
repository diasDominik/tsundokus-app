package uk.tsundokus.features.orders.domain.order

import uk.tsundokus.core.domain.util.DataError
import uk.tsundokus.core.domain.util.EmptyResult
import uk.tsundokus.core.domain.util.Result
import uk.tsundokus.features.orders.domain.models.Order

interface OrderService {
    suspend fun upsertOrder(order: Order): Result<Order, DataError.Remote>

    suspend fun deleteOrder(id: String): EmptyResult<DataError.Remote>

    suspend fun syncOrders(since: Long?): Result<OrderSync, DataError.Remote>
}
