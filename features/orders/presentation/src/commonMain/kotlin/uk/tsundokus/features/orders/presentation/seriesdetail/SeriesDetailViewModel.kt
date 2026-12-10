package uk.tsundokus.features.orders.presentation.seriesdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel
import uk.tsundokus.features.orders.domain.announcements.AnnouncedVolume
import uk.tsundokus.features.orders.domain.announcements.AnnouncementRepository
import uk.tsundokus.features.orders.domain.announcements.upcomingVolumes
import uk.tsundokus.features.orders.domain.order.OrderRepository
import uk.tsundokus.features.orders.domain.series.Series
import uk.tsundokus.features.orders.domain.series.toSeries
import kotlin.time.Duration.Companion.seconds

data class SeriesDetailState(
    val isLoading: Boolean = true,
    /** Null once loaded means the series is gone — its last order was deleted or retitled. */
    val series: Series? = null,
    val announced: List<AnnouncedVolume> = emptyList(),
)

@KoinViewModel
class SeriesDetailViewModel(
    @InjectedParam private val seriesKey: String,
    orderRepository: OrderRepository,
    announcementRepository: AnnouncementRepository,
) : ViewModel() {
    val state: StateFlow<SeriesDetailState> =
        combine(orderRepository.getOrders(), announcementRepository.announcements()) { orders, announced ->
            val series = orders.toSeries().firstOrNull { it.key == seriesKey }
            SeriesDetailState(
                isLoading = false,
                series = series,
                announced =
                    series
                        ?.let { upcomingVolumes(listOf(it), announced) }
                        ?.map { it.volume }
                        .orEmpty()
                        .sortedBy(AnnouncedVolume::number),
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5.seconds),
            initialValue = SeriesDetailState(),
        )
}
