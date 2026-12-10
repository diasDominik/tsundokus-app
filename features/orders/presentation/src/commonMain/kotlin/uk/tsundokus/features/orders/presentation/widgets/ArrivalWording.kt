package uk.tsundokus.features.orders.presentation.widgets

import uk.tsundokus.features.orders.domain.dates.isoPlusDays
import uk.tsundokus.features.orders.domain.models.OrderStatus

enum class ArrivalPhrase {
    RELEASES,

    ARRIVES,

    DELAYED_TO,

    OVERDUE,
}

enum class RelativeDay { TODAY, TOMORROW, OTHER }

fun WidgetArrival.phraseOn(today: String): ArrivalPhrase =
    when {
        status == OrderStatus.ORDERED.name -> ArrivalPhrase.RELEASES
        date < today -> ArrivalPhrase.OVERDUE
        status == OrderStatus.DELAYED.name -> ArrivalPhrase.DELAYED_TO
        else -> ArrivalPhrase.ARRIVES
    }

fun relativeDay(
    date: String,
    today: String,
): RelativeDay =
    when (date) {
        today -> RelativeDay.TODAY
        isoPlusDays(today, 1) -> RelativeDay.TOMORROW
        else -> RelativeDay.OTHER
    }
