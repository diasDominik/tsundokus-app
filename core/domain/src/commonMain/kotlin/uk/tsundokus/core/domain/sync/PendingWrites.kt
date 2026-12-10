package uk.tsundokus.core.domain.sync

import kotlinx.coroutines.flow.Flow

interface PendingWrites {
    fun observeCount(): Flow<Int>
}
