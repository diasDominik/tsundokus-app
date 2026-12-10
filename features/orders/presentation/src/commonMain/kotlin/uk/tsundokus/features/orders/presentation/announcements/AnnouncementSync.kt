package uk.tsundokus.features.orders.presentation.announcements

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.core.annotation.Named
import org.koin.core.annotation.Single
import uk.tsundokus.core.data.di.APPLICATION_SCOPE
import uk.tsundokus.core.domain.auth.SessionStorage
import uk.tsundokus.core.domain.util.Result
import uk.tsundokus.features.orders.domain.announcements.AnnouncementRepository
import uk.tsundokus.features.orders.domain.announcements.SeriesQuery
import uk.tsundokus.features.orders.domain.announcements.announcementQueries
import uk.tsundokus.features.orders.domain.dates.isoPlusDays
import uk.tsundokus.features.orders.domain.dates.todayIso
import uk.tsundokus.features.orders.domain.order.OrderRepository
import uk.tsundokus.features.orders.domain.series.toSeries
import kotlin.time.Duration.Companion.seconds

@Single
class AnnouncementSync(
    private val orderRepository: OrderRepository,
    private val announcementRepository: AnnouncementRepository,
    private val sessionStorage: SessionStorage,
    @Named(APPLICATION_SCOPE) private val appScope: CoroutineScope,
) {
    private var job: Job? = null

    /** Idempotent. */
    @OptIn(FlowPreview::class)
    fun start() {
        if (job != null) return
        job =
            appScope.launch {
                combine(
                    orderRepository.getOrders().map { it.toSeries().announcementQueries() },
                    sessionStorage.authState.map { it != null },
                ) { queries, signedIn -> if (signedIn) queries else emptyList() }
                    .distinctUntilChanged()
                    // Orders arrive in bursts at start and on sync; one request for the settled set.
                    .debounce(SETTLE)
                    .collectLatest(::refresh)
            }
    }

    private suspend fun refresh(queries: List<SeriesQuery>) {
        if (queries.isEmpty()) return
        // News is told at the user's reminder time, and today's may have passed: so the morning after.
        val notifyOn = isoPlusDays(todayIso(), 1) ?: return
        repeat(PENDING_TRIES) {
            val result = announcementRepository.refresh(queries, notifyOn)
            val pending = (result as? Result.Success)?.data ?: return
            if (!pending) return
            // The server goes on searching after it answers; by now it has usually finished.
            delay(PENDING_RETRY)
        }
    }

    private companion object {
        val SETTLE = 2.seconds

        // Defaults, not limits of the server.
        val PENDING_RETRY = 30.seconds
        const val PENDING_TRIES = 3
    }
}
