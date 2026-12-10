package uk.tsundokus.features.orders.presentation.comingup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tsundokuapp.features.orders.presentation.generated.resources.Res
import tsundokuapp.features.orders.presentation.generated.resources.coming_up_empty_caption
import tsundokuapp.features.orders.presentation.generated.resources.coming_up_empty_title
import tsundokuapp.features.orders.presentation.generated.resources.coming_up_out
import tsundokuapp.features.orders.presentation.generated.resources.series_detail_announced_volume
import uk.tsundokus.core.designsystem.preview.PreviewThemes
import uk.tsundokus.core.designsystem.theme.TsundokuTheme
import uk.tsundokus.core.domain.preferences.AppCurrency
import uk.tsundokus.core.presentation.navigation.bottomBarClearance
import uk.tsundokus.features.orders.domain.announcements.AnnouncedVolume
import uk.tsundokus.features.orders.domain.announcements.UpcomingVolume
import uk.tsundokus.features.orders.domain.announcements.upcomingVolumes
import uk.tsundokus.features.orders.domain.models.Order
import uk.tsundokus.features.orders.domain.models.OrderStatus
import uk.tsundokus.features.orders.domain.series.toSeries
import uk.tsundokus.features.orders.presentation.components.EmptyState
import uk.tsundokus.features.orders.presentation.components.SeriesThumbnail
import uk.tsundokus.features.orders.presentation.components.amountLabel
import uk.tsundokus.features.orders.presentation.components.fmtMonth

@Composable
fun ComingUpRoot(
    onOpenSeries: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ComingUpViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when {
        state.isLoading -> {
            Box(modifier = modifier)
        }

        state.groups.isEmpty() -> {
            EmptyState(
                title = stringResource(Res.string.coming_up_empty_title),
                caption = stringResource(Res.string.coming_up_empty_caption),
                modifier = modifier.fillMaxSize(),
            )
        }

        else -> {
            ComingUpScreen(groups = state.groups, onOpenSeries = onOpenSeries, modifier = modifier)
        }
    }
}

@Composable
private fun ComingUpScreen(
    groups: List<ComingUpGroup>,
    onOpenSeries: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = LIST_MAX_WIDTH).fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom =
                        16.dp + bottomBarClearance(),
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            groups.forEachIndexed { index, group ->
                item(key = "month-${group.month}") {
                    Text(
                        text = group.month?.let(::fmtMonth) ?: stringResource(Res.string.coming_up_out),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = if (index == 0) 0.dp else 16.dp),
                    )
                }
                items(group.volumes, key = { "${it.series.key}-${it.volume.number}" }) { upcoming ->
                    ComingUpRow(upcoming = upcoming, onClick = { onOpenSeries(upcoming.series.key) })
                }
            }
        }
    }
}

/** The same cap the tabs use, so the screens line up. */
private val LIST_MAX_WIDTH = 600.dp

@Composable
private fun ComingUpRow(
    upcoming: UpcomingVolume,
    onClick: () -> Unit,
) {
    val (series, volume) = upcoming
    OutlinedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // The series' own cover: the announced volume is not out yet, so the server has none for it.
            SeriesThumbnail(coverIsbn = series.coverIsbn, status = series.status)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = series.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(Res.string.series_detail_announced_volume, volume.number),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            volume.price?.let { amount ->
                volume.currency?.let { currency ->
                    Text(
                        text = amountLabel(amount, currency),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@PreviewThemes
@Composable
private fun ComingUpScreenPreview() {
    val series =
        listOf(
            Order(id = "1", title = "One Piece", volume = "113", status = OrderStatus.RECEIVED, createdAt = 1),
            Order(id = "2", title = "Frieren", volume = "13", status = OrderStatus.RECEIVED, createdAt = 2),
        ).toSeries()
    val announced =
        listOf(
            AnnouncedVolume(
                "onepiece",
                114,
                "One Piece 114",
                releaseMonth = "2027-02",
                price = 7.5,
                currency = AppCurrency.EUR,
            ),
            AnnouncedVolume(
                "onepiece",
                115,
                "One Piece 115",
                releaseMonth = "2027-06",
                price = 8.5,
                currency = AppCurrency.EUR,
            ),
            AnnouncedVolume(
                "frieren",
                14,
                "Frieren 14",
                releaseYear = 2025,
                price = 10.0,
                currency = AppCurrency.EUR,
            ),
        )
    TsundokuTheme {
        Surface {
            ComingUpScreen(
                groups = comingUpGroups(upcomingVolumes(series, announced), "2026-12"),
                onOpenSeries = {},
            )
        }
    }
}
