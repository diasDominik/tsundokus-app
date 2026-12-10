package uk.tsundokus.features.orders.presentation.comingup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.koin.core.annotation.KoinViewModel
import uk.tsundokus.features.orders.domain.announcements.AnnouncementRepository
import uk.tsundokus.features.orders.domain.announcements.UpcomingVolume
import uk.tsundokus.features.orders.domain.announcements.upcomingVolumes
import uk.tsundokus.features.orders.domain.dates.todayIso
import uk.tsundokus.features.orders.domain.order.OrderRepository
import uk.tsundokus.features.orders.domain.series.toSeries
import kotlin.time.Duration.Companion.seconds

data class ComingUpGroup(
    val month: String?,
    val volumes: List<UpcomingVolume>,
)

data class ComingUpState(
    val isLoading: Boolean = true,
    val groups: List<ComingUpGroup> = emptyList(),
)

@KoinViewModel
class ComingUpViewModel(
    orderRepository: OrderRepository,
    announcementRepository: AnnouncementRepository,
) : ViewModel() {
    val state: StateFlow<ComingUpState> =
        combine(orderRepository.getOrders(), announcementRepository.announcements()) { orders, announced ->
            ComingUpState(
                isLoading = false,
                groups = comingUpGroups(upcomingVolumes(orders.toSeries(), announced), todayIso().take(7)),
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5.seconds),
            initialValue = ComingUpState(),
        )
}

internal fun comingUpGroups(
    upcoming: List<UpcomingVolume>,
    currentMonth: String,
): List<ComingUpGroup> =
    upcoming
        .groupBy { it.volume.releaseMonth?.takeIf { month -> month >= currentMonth } }
        .map { (month, volumes) -> ComingUpGroup(month, volumes) }
        .sortedWith(compareBy(nullsFirst()) { it.month })
