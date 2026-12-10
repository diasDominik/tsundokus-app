package uk.tsundokus.core.domain.sync

interface SyncCursorStore {
    fun get(): Long?

    fun set(cursor: Long)

    fun clear()
}
