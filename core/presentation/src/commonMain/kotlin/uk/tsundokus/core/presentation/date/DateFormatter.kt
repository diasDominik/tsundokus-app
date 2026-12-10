package uk.tsundokus.core.presentation.date

/**
 * Field order, separators and month names vary by locale, so this comes from the platform's own formatter,
 * not a shared pattern.
 */
expect fun formatMediumDate(
    year: Int,
    month: Int,
    dayOfMonth: Int,
): String

expect fun formatShortMonthYear(
    year: Int,
    month: Int,
): String

/** Several months share a letter; the axis order tells them apart. */
expect fun formatNarrowMonth(month: Int): String
