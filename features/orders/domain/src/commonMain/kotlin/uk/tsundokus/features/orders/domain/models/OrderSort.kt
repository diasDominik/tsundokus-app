package uk.tsundokus.features.orders.domain.models

enum class OrderSort {
    RECENT,
    RELEASE,
    TITLE,
    PRICE,
    ;

    val defaultDirection: SortDirection
        get() =
            when (this) {
                RECENT, PRICE -> SortDirection.DESCENDING
                RELEASE, TITLE -> SortDirection.ASCENDING
            }
}

enum class SortDirection {
    ASCENDING,
    DESCENDING,
    ;

    fun flipped(): SortDirection = if (this == ASCENDING) DESCENDING else ASCENDING
}
