package uk.tsundokus.features.orders.presentation.readinglist

import androidx.compose.runtime.Stable
import uk.tsundokus.features.orders.domain.models.Order

@Stable
data class ReadingListState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val grouped: Map<ShelfSection, List<Order>> = emptyMap(),
    val shelf: List<Order> = emptyList(),
    val picked: Set<String>? = null,
) {
    val isPicking: Boolean get() = picked != null

    val shown: List<Order> get() = grouped.values.flatten()

    /** An empty shelf means something different once a search is on: no matches, not nothing owned. */
    val isFiltered: Boolean
        get() = searchQuery.isNotBlank()
}
