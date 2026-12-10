package uk.tsundokus.features.orders.domain.validation

import uk.tsundokus.features.orders.domain.models.Isbn
import uk.tsundokus.features.orders.domain.models.Order
import uk.tsundokus.features.orders.domain.models.OrderStatus

object OrderValidator {
    private const val DEFAULT_DECIMALS = 2

    fun isTitleValid(title: String): Boolean = title.isNotBlank()

    fun isRequiredTextValid(value: String): Boolean = value.isNotBlank()

    fun isIsbnValid(isbn: String): Boolean = Isbn.normalize(isbn) != null

    /** A cancelled order does not count: the volume never came, so ordering it again is no duplicate. */
    fun isIsbnTaken(
        isbn: String,
        orders: List<Order>,
    ): Boolean {
        val normalized = Isbn.normalize(isbn) ?: return false
        return orders.any { it.isbn == normalized && it.status != OrderStatus.CANCELLED }
    }

    /** A required date must be set; the picker guarantees the format, so presence is enough. */
    fun isRequiredDateValid(isoDate: String): Boolean = isoDate.isNotBlank()

    /**
     * ISO dates are zero-padded, so a string comparison orders them. A blank on either side is no violation: an
     * order can be shipped before its arrival is recorded.
     */
    fun isBefore(
        isoDate: String,
        floor: String,
    ): Boolean = isoDate.isNotBlank() && floor.isNotBlank() && isoDate < floor

    /** Zero is allowed: a free or gifted volume is still a real price. */
    fun isPriceValid(price: String): Boolean {
        val amount = price.toDoubleOrNull() ?: return false
        return amount >= 0.0
    }

    /**
     * A comma becomes a dot, as many locales' decimal keypads emit one. Without decimals, like the yen, a
     * separator can only be grouping ("1,200"), so it is skipped. A keyboard type is only a hint, so this is
     * what keeps the value numeric.
     */
    fun sanitizePrice(
        input: String,
        maxDecimals: Int = DEFAULT_DECIMALS,
    ): String {
        val builder = StringBuilder()
        var seenSeparator = false
        var decimals = 0
        for (char in input) {
            when {
                // Not Char.isDigit(): that accepts non-ASCII digits, which cannot be parsed back.
                char in '0'..'9' -> {
                    if (seenSeparator) {
                        if (decimals == maxDecimals) continue
                        decimals++
                    }
                    builder.append(char)
                }

                (char == '.' || char == ',') && !seenSeparator && builder.isNotEmpty() && maxDecimals > 0 -> {
                    // (With no decimals the separator falls through and is skipped as grouping.)
                    seenSeparator = true
                    builder.append('.')
                }
            }
        }
        return builder.toString()
    }
}
