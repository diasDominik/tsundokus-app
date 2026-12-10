package uk.tsundokus.features.orders.presentation.addeditorder

import uk.tsundokus.core.domain.preferences.AppCurrency
import uk.tsundokus.features.orders.domain.models.OrderStatus
import uk.tsundokus.features.orders.domain.models.ReadState

data class AddEditOrderState(
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val publisher: String = "",
    val volume: String = "",
    val isbn: String = "",
    val store: String = "",
    val price: String = "",
    val currency: AppCurrency = AppCurrency.EUR,
    val status: OrderStatus = OrderStatus.ORDERED,
    val readState: ReadState = ReadState.WANT,
    val orderDate: String = "",
    val releaseDate: String = "",
    val shipDate: String = "",
    val eta: String = "",
    val receivedDate: String = "",
    val delayedTo: String = "",
    val isEdit: Boolean = false,
    val errors: Set<OrderFormField> = emptySet(),
    val isSaving: Boolean = false,
    val isDirty: Boolean = false,
    val suggestionField: OrderFormField? = null,
    val suggestions: List<String> = emptyList(),
    val isLookingUpBook: Boolean = false,
    val coverIsbn: String? = null,
    val suggestedCurrencies: List<AppCurrency> = emptyList(),
) {
    // Copying rather than listing the fields keeps this correct when a field is added.
    internal fun formOnly(): AddEditOrderState =
        copy(
            errors = emptySet(),
            isSaving = false,
            isDirty = false,
            suggestionField = null,
            suggestions = emptyList(),
            isLookingUpBook = false,
            coverIsbn = null,
            suggestedCurrencies = emptyList(),
        )
}

enum class OrderFormField {
    TITLE,
    ISBN,
    AUTHOR,
    PUBLISHER,
    STORE,
    PRICE,
    ORDER_DATE,
    SHIP_DATE,
    ETA,
    RECEIVED_DATE,
    DELAYED_TO,
}
