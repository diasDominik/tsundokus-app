package uk.tsundokus.features.orders.domain.book

import uk.tsundokus.core.domain.util.DataError
import uk.tsundokus.core.domain.util.Result

interface BookRepository {
    suspend fun lookup(isbn: String): Result<BookInfo?, DataError.Remote>
}
