package uk.tsundokus.features.orders.presentation.navigation

const val ORDER_LINK_PATH = "/orders"

const val SERIES_LINK_PATH = "/series"

// The app's custom scheme, so it never leaves the app.
fun orderDeepLink(orderId: String): String = "tsundokus://tsundokus.uk$ORDER_LINK_PATH/$orderId"

// No encoding needed: a series key is letters and digits only.
fun seriesDeepLink(seriesKey: String): String = "tsundokus://tsundokus.uk$SERIES_LINK_PATH/$seriesKey"
