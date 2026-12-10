package uk.tsundokus.features.orders.presentation.widgets

fun interface WidgetPublisher {
    suspend fun publish(snapshot: WidgetSnapshot)
}

object NoWidgetPublisher : WidgetPublisher {
    override suspend fun publish(snapshot: WidgetSnapshot) = Unit
}
