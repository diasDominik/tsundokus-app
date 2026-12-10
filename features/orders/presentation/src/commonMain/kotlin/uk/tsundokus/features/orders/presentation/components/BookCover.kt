package uk.tsundokus.features.orders.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.stringResource
import uk.tsundokus.core.data.AppBuildInfo
import uk.tsundokus.core.designsystem.icon.TsundokuIcons
import uk.tsundokus.features.orders.domain.models.OrderStatus

// The same URL for every device and order with that ISBN, so each cover is downloaded once.
fun coverUrl(isbn: String): String = "${AppBuildInfo.baseUrl.trimEnd('/')}/api/books/$isbn/cover.jpg"

/** Books are roughly 1:1.4; every cover is drawn at that ratio so nothing shifts once it loads. */
private const val COVER_ASPECT = 1.4f

/**
 * Only call this for an ISBN the server has a cover for, so lists don't ask for covers that don't exist.
 * [placeholder] shows until the image arrives, so the layout never waits on the network or jumps.
 */
@Composable
fun BookCover(
    isbn: String,
    width: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    placeholder: @Composable () -> Unit = {},
) {
    CoverFrame(width = width, modifier = modifier) {
        placeholder()
        AsyncImage(
            model = coverUrl(isbn),
            contentDescription = contentDescription,
            // Coil decodes at this laid-out size, so a list of thumbnails holds thumbnails in memory,
            // not full images.
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
    }
}

@Composable
fun OrderThumbnail(
    isbn: String,
    hasCover: Boolean,
    status: OrderStatus,
    modifier: Modifier = Modifier,
) {
    if (!hasCover || isbn.isBlank()) {
        StatusTile(status = status, modifier = modifier)
        return
    }
    val statusLabel = stringResource(status.labelRes)
    // The dot alone says nothing to a screen reader, so the status is announced for the whole thumbnail.
    Box(modifier = modifier.semantics { contentDescription = statusLabel }) {
        BookCover(
            isbn = isbn,
            width = 40.dp,
            placeholder = { StatusTile(status = status, size = 28.dp) },
        )
        StatusDot(status = status, modifier = Modifier.align(Alignment.BottomEnd))
    }
}

@Composable
fun SeriesThumbnail(
    coverIsbn: String?,
    status: OrderStatus,
    modifier: Modifier = Modifier,
) {
    val statusLabel = stringResource(status.labelRes)
    Box(modifier = modifier.semantics { contentDescription = statusLabel }) {
        if (coverIsbn == null) {
            CoverFrame(width = 40.dp) {
                Icon(
                    imageVector = TsundokuIcons.LibraryBooks,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        } else {
            BookCover(isbn = coverIsbn, width = 40.dp)
        }
        StatusDot(status = status, modifier = Modifier.align(Alignment.BottomEnd))
    }
}

// On the shelf a book's delivery status is noise; only books still on the way keep their status tile.
@Composable
fun ShelfThumbnail(
    isbn: String,
    hasCover: Boolean,
    status: OrderStatus,
    modifier: Modifier = Modifier,
) {
    // One slot as wide as the status tile, so titles line up whichever visual a row gets.
    Box(modifier = modifier.width(44.dp), contentAlignment = Alignment.Center) {
        when {
            hasCover && isbn.isNotBlank() -> {
                BookCover(isbn = isbn, width = 40.dp, placeholder = { BookPlaceholderIcon() })
            }

            status == OrderStatus.RECEIVED -> {
                CoverFrame(width = 40.dp) { BookPlaceholderIcon() }
            }

            else -> {
                StatusTile(status = status)
            }
        }
    }
}

@Composable
private fun BookPlaceholderIcon() {
    Icon(
        imageVector = TsundokuIcons.LibraryBooks,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
    )
}

@Composable
private fun CoverFrame(
    width: Dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier =
            modifier
                .size(width, width * COVER_ASPECT)
                .clip(RoundedCornerShape(width * 0.12f))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/** A status as a small coloured circle, ringed in the surface colour so it stands off a cover. */
@Composable
private fun StatusDot(
    status: OrderStatus,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(12.dp)
                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                .clip(CircleShape)
                .background(status.accentColor()),
    )
}
