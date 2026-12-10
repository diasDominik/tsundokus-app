package uk.tsundokus.features.orders.database.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * The whole order state already lives in [OrderEntity], so a row only records which order is dirty. Keyed
 * by [orderId] so repeated edits coalesce into one pending write.
 */
@Entity(tableName = "pending_order_ops")
data class PendingOrderOpEntity(
    @PrimaryKey val orderId: String,
    val type: String,
    val createdAt: Long,
) {
    enum class Type { UPSERT, DELETE }
}
