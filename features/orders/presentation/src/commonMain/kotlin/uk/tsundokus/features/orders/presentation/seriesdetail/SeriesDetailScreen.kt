package uk.tsundokus.features.orders.presentation.seriesdetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import tsundokuapp.features.orders.presentation.generated.resources.Res
import tsundokuapp.features.orders.presentation.generated.resources.series_detail_announced
import tsundokuapp.features.orders.presentation.generated.resources.series_detail_announced_order
import tsundokuapp.features.orders.presentation.generated.resources.series_detail_announced_out
import tsundokuapp.features.orders.presentation.generated.resources.series_detail_announced_volume
import tsundokuapp.features.orders.presentation.generated.resources.series_detail_extras
import tsundokuapp.features.orders.presentation.generated.resources.series_detail_gone
import tsundokuapp.features.orders.presentation.generated.resources.series_detail_order_next
import tsundokuapp.features.orders.presentation.generated.resources.series_detail_volumes
import tsundokuapp.features.orders.presentation.generated.resources.series_legend_missing
import tsundokuapp.features.orders.presentation.generated.resources.series_legend_on_the_way
import tsundokuapp.features.orders.presentation.generated.resources.series_volume_missing_cd
import tsundokuapp.features.orders.presentation.generated.resources.series_volume_on_the_way_cd
import tsundokuapp.features.orders.presentation.generated.resources.series_volume_received_cd
import uk.tsundokus.core.designsystem.buttons.TsundokuButton
import uk.tsundokus.core.designsystem.preview.PreviewThemes
import uk.tsundokus.core.designsystem.theme.TsundokuTheme
import uk.tsundokus.core.domain.preferences.AppCurrency
import uk.tsundokus.features.orders.domain.announcements.AnnouncedVolume
import uk.tsundokus.features.orders.domain.dates.todayIso
import uk.tsundokus.features.orders.domain.models.Order
import uk.tsundokus.features.orders.domain.models.OrderStatus
import uk.tsundokus.features.orders.domain.models.ReadState
import uk.tsundokus.features.orders.domain.models.formatAmount
import uk.tsundokus.features.orders.domain.series.Series
import uk.tsundokus.features.orders.domain.series.SeriesVolume
import uk.tsundokus.features.orders.domain.series.VolumeState
import uk.tsundokus.features.orders.domain.series.toSeries
import uk.tsundokus.features.orders.presentation.addeditorder.OrderPrefill
import uk.tsundokus.features.orders.presentation.components.BookCover
import uk.tsundokus.features.orders.presentation.components.EmptyState
import uk.tsundokus.features.orders.presentation.components.OrderRow
import uk.tsundokus.features.orders.presentation.components.accentColor
import uk.tsundokus.features.orders.presentation.components.amountLabel
import uk.tsundokus.features.orders.presentation.components.containerColor
import uk.tsundokus.features.orders.presentation.components.fmtMonth
import uk.tsundokus.features.orders.presentation.components.fullLabelRes
import uk.tsundokus.features.orders.presentation.components.labelRes
import uk.tsundokus.features.orders.presentation.components.onContainerColor
import uk.tsundokus.features.orders.presentation.serieslist.SeriesSummary

@Composable
fun SeriesDetailRoot(
    seriesKey: String,
    onOpenOrder: (String) -> Unit,
    onOrderVolume: (OrderPrefill) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SeriesDetailViewModel =
        koinViewModel(
            key = seriesKey,
            parameters = { parametersOf(seriesKey) },
        ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val series = state.series
    when {
        state.isLoading -> {
            Box(modifier = modifier)
        }

        series == null -> {
            EmptyState(title = stringResource(Res.string.series_detail_gone), caption = "", modifier = modifier)
        }

        else -> {
            SeriesDetailScreen(
                series = series,
                announced = state.announced,
                onOpenOrder = onOpenOrder,
                onOrderVolume = { onOrderVolume(series.nextOrderPrefill()) },
                onOrderAnnounced = { volume -> onOrderVolume(series.announcedOrderPrefill(volume)) },
                modifier = modifier,
            )
        }
    }
}

/** The next volume of [this] series, filled in the way its latest volume was ordered. */
internal fun Series.nextOrderPrefill(): OrderPrefill {
    val details = this.details
    return OrderPrefill(
        title = title,
        author = details.author,
        publisher = details.publisher,
        store = details.store,
        volume = nextVolumeLabel.orEmpty(),
        currencyCode = details.currency.code,
        price = details.price?.let { formatAmount(it, details.currency.decimals) }.orEmpty(),
    )
}

// The user's spelling of the publisher stays; the DNB's only fills a series without one.
internal fun Series.announcedOrderPrefill(volume: AnnouncedVolume): OrderPrefill {
    val details = this.details
    val listPrice = volume.price
    val listCurrency = volume.currency
    val priced = listPrice != null && listCurrency != null
    return OrderPrefill(
        title = title,
        author = details.author,
        publisher = details.publisher.ifBlank { volume.publisher.orEmpty() },
        store = details.store,
        volume = volumeLabel(volume.number),
        isbn = volume.isbn.orEmpty(),
        currencyCode = if (priced) listCurrency.code else details.currency.code,
        price =
            if (priced) {
                formatAmount(listPrice, listCurrency.decimals)
            } else {
                details.price?.let { formatAmount(it, details.currency.decimals) }.orEmpty()
            },
    )
}

@Composable
private fun SeriesDetailScreen(
    series: Series,
    onOpenOrder: (String) -> Unit,
    onOrderVolume: () -> Unit,
    modifier: Modifier = Modifier,
    announced: List<AnnouncedVolume> = emptyList(),
    onOrderAnnounced: (AnnouncedVolume) -> Unit = {},
) {
    Box(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier.widthIn(max = DETAIL_MAX_WIDTH).fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SeriesHeader(series)
            if (series.isOneShot) {
                series.orders.forEach { order ->
                    OrderRow(order = order, today = todayIso(), onClick = { onOpenOrder(order.id) })
                }
            } else {
                SectionTitle(stringResource(Res.string.series_detail_volumes))
                VolumeStrip(series = series, onOpenOrder = onOpenOrder)
                if (announced.isNotEmpty()) {
                    AnnouncedVolumes(volumes = announced, onOrder = onOrderAnnounced)
                }
                if (series.extras.isNotEmpty()) {
                    SectionTitle(stringResource(Res.string.series_detail_extras))
                    series.extras.forEach { order ->
                        OrderRow(order = order, today = todayIso(), onClick = { onOpenOrder(order.id) })
                    }
                }
                // An announced next volume has its own Order on its card.
                series.nextVolume?.takeIf { next -> announced.none { it.number == next } }?.let { next ->
                    TsundokuButton(
                        text = stringResource(Res.string.series_detail_order_next, next),
                        onClick = onOrderVolume,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

private val DETAIL_MAX_WIDTH = 600.dp

@Composable
private fun SeriesHeader(series: Series) {
    Row(verticalAlignment = Alignment.Top) {
        series.coverIsbn?.let { isbn ->
            BookCover(isbn = isbn, width = 88.dp, modifier = Modifier.padding(end = 16.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = series.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            val byline = listOf(series.author, series.publisher).filter(String::isNotBlank).joinToString(" · ")
            if (byline.isNotEmpty()) {
                Text(
                    text = byline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            SeriesSummary(series)
        }
    }
}

@Composable
private fun AnnouncedVolumes(
    volumes: List<AnnouncedVolume>,
    onOrder: (AnnouncedVolume) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(Res.string.series_detail_announced))
        volumes.forEach { volume -> AnnouncedVolumeCard(volume = volume, onOrder = { onOrder(volume) }) }
    }
}

@Composable
private fun AnnouncedVolumeCard(
    volume: AnnouncedVolume,
    onOrder: () -> Unit,
) {
    OutlinedCard(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        // The button carries 12 dp of its own padding: 4 more makes the right edge match the left.
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.series_detail_announced_volume, volume.number),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = announcedMeta(volume),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onOrder) {
                Text(stringResource(Res.string.series_detail_announced_order))
            }
        }
    }
}

@Composable
internal fun announcedMeta(volume: AnnouncedVolume): String {
    val month = volume.releaseMonth?.let(::fmtMonth) ?: stringResource(Res.string.series_detail_announced_out)
    val price = volume.price?.let { amount -> volume.currency?.let { amountLabel(amount, it) } }
    return listOfNotNull(month, price).joinToString(" · ")
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Medium,
    )
}

/**
 * Every volume from the first to the last the user has: received ones filled in their reading colour
 * (the same as the rows' reading badge), those on the way outlined in their status colour, gaps dashed.
 * Tapping one opens its order. A legend below names only the kinds of tile this series shows.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VolumeStrip(
    series: Series,
    onOpenOrder: (String) -> Unit,
) {
    val byNumber = remember(series) { series.volumes.associateBy(SeriesVolume::number) }
    val numbers = series.volumeRange
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            numbers.forEach { number ->
                val volume = byNumber[number]
                if (volume == null) {
                    MissingVolumeTile(number)
                } else {
                    VolumeTile(volume = volume, onClick = { onOpenOrder(volume.latestOrder.id) })
                }
            }
        }
        VolumeLegend(volumes = series.volumes, hasGaps = numbers.any { it !in byNumber })
    }
}

/** What the tile colours mean, listing only those present: reading states, then on the way, then gaps. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VolumeLegend(
    volumes: List<SeriesVolume>,
    hasGaps: Boolean,
) {
    val received = volumes.filter { it.state == VolumeState.RECEIVED }
    val onTheWay = volumes.firstOrNull { it.state == VolumeState.ON_THE_WAY }
    // Decorative for screen readers: every tile already says its own state.
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.clearAndSetSemantics {},
    ) {
        ReadState.entries
            .filter { state -> received.any { it.latestOrder.readState == state } }
            .forEach { state ->
                LegendEntry(stringResource(state.fullLabelRes)) {
                    Box(Modifier.fillMaxSize().background(state.containerColor(), LEGEND_SHAPE))
                }
            }
        if (onTheWay != null) {
            val accent = onTheWay.latestOrder.status.accentColor()
            LegendEntry(stringResource(Res.string.series_legend_on_the_way)) {
                Box(Modifier.fillMaxSize().border(1.5.dp, accent, LEGEND_SHAPE))
            }
        }
        if (hasGaps) {
            LegendEntry(stringResource(Res.string.series_legend_missing)) {
                Box(Modifier.fillMaxSize().dashedOutline(MaterialTheme.colorScheme.outline, 3.dp))
            }
        }
    }
}

private val LEGEND_SWATCH = 12.dp
private val LEGEND_SHAPE = RoundedCornerShape(4.dp)

@Composable
private fun LegendEntry(
    label: String,
    swatch: @Composable () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(LEGEND_SWATCH)) { swatch() }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** A dashed rounded outline, the mark for a volume the user doesn't have. */
private fun Modifier.dashedOutline(
    color: Color,
    corner: Dp,
): Modifier =
    drawBehind {
        drawRoundRect(
            color = color,
            cornerRadius = CornerRadius(corner.toPx()),
            style =
                Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                ),
        )
    }

private val TILE_SIZE = 44.dp
private val TILE_SHAPE = RoundedCornerShape(10.dp)

@Composable
private fun VolumeTile(
    volume: SeriesVolume,
    onClick: () -> Unit,
) {
    val status = volume.latestOrder.status
    val readState = volume.latestOrder.readState
    val description =
        when (volume.state) {
            VolumeState.RECEIVED -> {
                stringResource(
                    Res.string.series_volume_received_cd,
                    volume.number,
                    stringResource(readState.fullLabelRes),
                )
            }

            VolumeState.ON_THE_WAY -> {
                stringResource(
                    Res.string.series_volume_on_the_way_cd,
                    volume.number,
                    stringResource(status.labelRes),
                )
            }
        }
    val received = volume.state == VolumeState.RECEIVED
    Box(
        modifier =
            Modifier
                .size(TILE_SIZE)
                .clip(TILE_SHAPE)
                .background(if (received) readState.containerColor() else Color.Transparent)
                .border(BorderStroke(2.dp, if (received) Color.Transparent else status.accentColor()), TILE_SHAPE)
                .clickable(onClick = onClick)
                .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = volume.number.toString(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = if (received) readState.onContainerColor() else status.accentColor(),
        )
    }
}

@Composable
private fun MissingVolumeTile(number: Int) {
    val description = stringResource(Res.string.series_volume_missing_cd, number)
    val outline = MaterialTheme.colorScheme.outline
    Box(
        modifier =
            Modifier
                .size(TILE_SIZE)
                .dashedOutline(outline, 10.dp)
                .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewThemes
@Composable
private fun SeriesDetailScreenPreview() {
    val orders =
        (1..8).filter { it != 6 }.map { number ->
            Order(
                id = "$number",
                title = "One Piece",
                author = "Eiichiro Oda",
                volume = "Vol. $number",
                status = if (number == 8) OrderStatus.SHIPPED else OrderStatus.RECEIVED,
                readState =
                    when {
                        number <= 3 -> ReadState.READ
                        number == 4 -> ReadState.READING
                        else -> ReadState.WANT
                    },
                createdAt = number.toLong(),
            )
        }
    TsundokuTheme {
        Surface {
            SeriesDetailScreen(
                series = orders.toSeries().single(),
                onOpenOrder = {},
                onOrderVolume = {},
                announced =
                    listOf(
                        AnnouncedVolume(
                            seriesKey = "onepiece",
                            number = 9,
                            title = "One Piece 9",
                            releaseMonth = "2027-02",
                            price = 7.5,
                            currency = AppCurrency.EUR,
                        ),
                    ),
            )
        }
    }
}
