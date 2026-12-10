package uk.tsundokus.features.orders.presentation.scantoreceive

import uk.tsundokus.features.orders.domain.models.Order

data class ScanToReceiveState(
    val manualIsbn: String = "",
    val isManualIsbnInvalid: Boolean = false,
    // The camera ignores it: the book is usually still in view when it re-arms.
    val lastIsbn: String? = null,
    val outcome: ScanOutcome? = null,
    val picking: OrderPick? = null,
    val isBusy: Boolean = false,
) {
    /** The camera is off while a choice is pending or a write is on its way, so it cannot race either. */
    val isCameraActive: Boolean get() = picking == null && !isBusy
}

sealed interface ScanOutcome {
    data class Received(
        val order: Order,
        val previous: Order,
    ) : ScanOutcome

    data class Undone(val order: Order) : ScanOutcome

    data class AlreadyReceived(val order: Order) : ScanOutcome
}

data class OrderPick(
    val isbn: String,
    val reason: Reason,
    val orders: List<Order>,
) {
    enum class Reason {
        DUPLICATE,

        UNKNOWN,
    }
}
