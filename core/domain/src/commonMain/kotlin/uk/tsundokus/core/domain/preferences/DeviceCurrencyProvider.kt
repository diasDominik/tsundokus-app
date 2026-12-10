package uk.tsundokus.core.domain.preferences

interface DeviceCurrencyProvider {
    fun currentCurrency(): AppCurrency?
}
