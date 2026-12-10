package uk.tsundokus.core.domain.sync

import kotlinx.coroutines.flow.StateFlow

interface LastServerContactStore {
    val lastContactAt: StateFlow<Long?>

    fun record(serverTimeMillis: Long)

    fun clear()
}
