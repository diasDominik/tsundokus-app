package uk.tsundokus.features.orders.presentation.scantoreceive

sealed interface ScanToReceiveAction {
    data class OnIsbnScanned(val isbn: String) : ScanToReceiveAction

    data class OnManualIsbnChange(val value: String) : ScanToReceiveAction

    data object OnManualIsbnSubmit : ScanToReceiveAction

    data class OnOrderPicked(val orderId: String) : ScanToReceiveAction

    data object OnPickDismissed : ScanToReceiveAction

    data object OnAddAsNewOrder : ScanToReceiveAction

    data object OnUndo : ScanToReceiveAction
}
