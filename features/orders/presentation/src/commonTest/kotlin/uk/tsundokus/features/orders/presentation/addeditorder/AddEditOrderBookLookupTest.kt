package uk.tsundokus.features.orders.presentation.addeditorder

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uk.tsundokus.core.domain.preferences.AppCurrency
import uk.tsundokus.core.domain.preferences.AppPreferencesRepository
import uk.tsundokus.core.domain.preferences.ThemeMode
import uk.tsundokus.core.domain.util.DataError
import uk.tsundokus.core.domain.util.EmptyResult
import uk.tsundokus.core.domain.util.Result
import uk.tsundokus.features.orders.domain.book.BookInfo
import uk.tsundokus.features.orders.domain.dates.todayIso
import uk.tsundokus.features.orders.domain.models.Order
import uk.tsundokus.features.orders.domain.models.OrderStatus
import uk.tsundokus.features.orders.domain.models.ReadState
import uk.tsundokus.features.orders.domain.order.OrderRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val ISBN = "9784088820453"
private const val OTHER_ISBN = "9780439420891"

private val otherBook =
    BookInfo(
        isbn = OTHER_ISBN,
        title = "Harry Potter and the Chamber of Secrets",
        author = "J. K. Rowling",
        publisher = "Scholastic",
        volume = null,
        releaseDate = null,
        hasCover = false,
    )

private val book =
    BookInfo(
        isbn = ISBN,
        title = "姫様\"拷問\"の時間です",
        author = "春原ロビンソン, ひらけい",
        publisher = "集英社",
        volume = "1",
        releaseDate = "2019-09-04",
        hasCover = true,
    )

private val pricedBook = book.copy(price = 594.0, currency = AppCurrency.fromCode("JPY"))

private class SavingOrderRepository(
    private val existing: Order? = null,
) : OrderRepository {
    var saved: Order? = null

    override fun getOrders(): Flow<List<Order>> = flowOf(emptyList())

    override fun getOrderById(id: String): Flow<Order?> = flowOf(existing)

    override suspend fun fetchOrders(): EmptyResult<DataError.Remote> = Result.Success(Unit)

    override suspend fun createOrder(order: Order): Result<Order, DataError.Remote> {
        saved = order
        return Result.Success(order)
    }

    override suspend fun updateOrder(order: Order): Result<Order, DataError.Remote> = createOrder(order)

    override suspend fun deleteOrder(id: String): EmptyResult<DataError.Remote> = Result.Success(Unit)

    override suspend fun updateOrders(orders: List<Order>): EmptyResult<DataError.Remote> = error("unused")

    override suspend fun deleteOrders(ids: Collection<String>): EmptyResult<DataError.Remote> = error("unused")

    override suspend fun setStatus(
        id: String,
        status: OrderStatus,
    ): Result<Order, DataError.Remote> = error("unused")

    override suspend fun reportDelay(
        id: String,
        delayedTo: String,
    ): Result<Order, DataError.Remote> = error("unused")

    override suspend fun setReadState(
        id: String,
        readState: ReadState,
    ): Result<Order, DataError.Remote> = error("unused")
}

private object EuroPreferences : AppPreferencesRepository {
    override fun themeMode(): Flow<ThemeMode> = flowOf(ThemeMode.SYSTEM)

    override suspend fun setThemeMode(mode: ThemeMode) = Unit

    override fun currency(): Flow<AppCurrency> = flowOf(AppCurrency.EUR)

    override suspend fun setCurrency(currency: AppCurrency) = Unit
}

/** Runs on a StandardTestDispatcher so the typing pause can be stepped through with virtual time. */
@OptIn(ExperimentalCoroutinesApi::class)
class AddEditOrderBookLookupTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(
        books: FakeBookRepository = FakeBookRepository(mapOf(ISBN to book)),
        orders: OrderRepository = SavingOrderRepository(),
        args: AddEditOrderArgs = AddEditOrderArgs(),
    ) = AddEditOrderViewModel(
        args = args,
        orderRepository = orders,
        appPreferencesRepository = EuroPreferences,
        bookRepository = books,
    )

    @Test
    fun `a scanned ISBN fills the blank fields`() =
        runTest(dispatcher) {
            val sut = viewModel()
            advanceUntilIdle()

            sut.onAction(AddEditOrderAction.OnIsbnScanned(ISBN))
            advanceUntilIdle()

            val state = sut.state.value
            assertEquals(book.title, state.title)
            assertEquals(book.author, state.author)
            assertEquals(book.publisher, state.publisher)
            assertEquals("1", state.volume)
            assertEquals("2019-09-04", state.releaseDate)
            assertEquals(ISBN, state.coverIsbn)
        }

    @Test
    fun `what the user typed is never overwritten`() =
        runTest(dispatcher) {
            val sut = viewModel()
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnTitleChange("My own title"))

            sut.onAction(AddEditOrderAction.OnIsbnScanned(ISBN))
            advanceUntilIdle()

            assertEquals("My own title", sut.state.value.title)
            assertEquals(book.author, sut.state.value.author)
        }

    @Test
    fun `picking another ISBN replaces what the lookup filled in for the first`() =
        runTest(dispatcher) {
            val sut = viewModel(FakeBookRepository(mapOf(ISBN to book, OTHER_ISBN to otherBook)))
            advanceUntilIdle()

            sut.onAction(AddEditOrderAction.OnIsbnRead(ISBN))
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnIsbnRead(OTHER_ISBN))
            advanceUntilIdle()

            val state = sut.state.value
            assertEquals(otherBook.title, state.title)
            assertEquals(otherBook.author, state.author)
            assertEquals(otherBook.publisher, state.publisher)
            // The second book has no volume or release date: the first book's are gone, not kept.
            assertEquals("", state.volume)
            assertEquals("", state.releaseDate)
        }

    @Test
    fun `a book's list price fills the price in its own currency`() =
        runTest(dispatcher) {
            val sut = viewModel(FakeBookRepository(mapOf(ISBN to pricedBook)))
            advanceUntilIdle()

            sut.onAction(AddEditOrderAction.OnIsbnScanned(ISBN))
            advanceUntilIdle()

            assertEquals("594", sut.state.value.price)
            assertEquals(AppCurrency.fromCode("JPY"), sut.state.value.currency)
        }

    @Test
    fun `the list price goes again with the book it came with`() =
        runTest(dispatcher) {
            val sut = viewModel(FakeBookRepository(mapOf(ISBN to pricedBook, OTHER_ISBN to otherBook)))
            advanceUntilIdle()

            sut.onAction(AddEditOrderAction.OnIsbnRead(ISBN))
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnIsbnRead(OTHER_ISBN))
            advanceUntilIdle()

            assertEquals("", sut.state.value.price)
            assertEquals(AppCurrency.EUR, sut.state.value.currency)
        }

    @Test
    fun `a price or currency the user set keeps the list price out`() =
        runTest(dispatcher) {
            val typed = viewModel(FakeBookRepository(mapOf(ISBN to pricedBook)))
            val picked = viewModel(FakeBookRepository(mapOf(ISBN to pricedBook)))
            advanceUntilIdle()
            typed.onAction(AddEditOrderAction.OnPriceChange("5.00"))
            picked.onAction(AddEditOrderAction.OnCurrencySelected(AppCurrency.USD))

            typed.onAction(AddEditOrderAction.OnIsbnScanned(ISBN))
            picked.onAction(AddEditOrderAction.OnIsbnScanned(ISBN))
            advanceUntilIdle()

            assertEquals("5.00" to AppCurrency.EUR, typed.state.value.price to typed.state.value.currency)
            assertEquals("" to AppCurrency.USD, picked.state.value.price to picked.state.value.currency)
        }

    @Test
    fun `what the user changed after a lookup survives the next one`() =
        runTest(dispatcher) {
            val sut = viewModel(FakeBookRepository(mapOf(ISBN to book, OTHER_ISBN to otherBook)))
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnIsbnRead(ISBN))
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnTitleChange("My own title"))

            sut.onAction(AddEditOrderAction.OnIsbnRead(OTHER_ISBN))
            advanceUntilIdle()

            assertEquals("My own title", sut.state.value.title)
            assertEquals(otherBook.author, sut.state.value.author)
        }

    @Test
    fun `an ISBN nothing is known about clears the previous book's details`() =
        runTest(dispatcher) {
            val sut = viewModel(FakeBookRepository(mapOf(ISBN to book)))
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnIsbnRead(ISBN))
            advanceUntilIdle()

            sut.onAction(AddEditOrderAction.OnIsbnRead(OTHER_ISBN))
            advanceUntilIdle()

            assertEquals("", sut.state.value.title)
            assertEquals("", sut.state.value.author)
        }

    @Test
    fun `a failed lookup leaves the previous book's details alone`() =
        runTest(dispatcher) {
            val books = FakeBookRepository(mapOf(ISBN to book))
            val sut = viewModel(books)
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnIsbnRead(ISBN))
            advanceUntilIdle()

            // Offline says nothing about the new ISBN, so there is no reason to empty the form.
            books.failing = true
            sut.onAction(AddEditOrderAction.OnIsbnRead(OTHER_ISBN))
            advanceUntilIdle()

            assertEquals(book.title, sut.state.value.title)
        }

    @Test
    fun `a typed ISBN waits for a pause before it is looked up`() =
        runTest(dispatcher) {
            val books = FakeBookRepository(mapOf(ISBN to book))
            val sut = viewModel(books)
            advanceUntilIdle()

            sut.onAction(AddEditOrderAction.OnIsbnChange(ISBN))
            advanceTimeBy(300)
            runCurrent()
            assertTrue(books.lookedUp.isEmpty())

            advanceTimeBy(200)
            runCurrent()
            assertEquals(listOf(ISBN), books.lookedUp)
        }

    @Test
    fun `typing on cancels the lookup for the ISBN before`() =
        runTest(dispatcher) {
            val books = FakeBookRepository(mapOf(ISBN to book))
            val sut = viewModel(books)
            advanceUntilIdle()

            // The first ten digits of this ISBN-13 are a valid ISBN-10 of another book.
            sut.onAction(AddEditOrderAction.OnIsbnChange("4088820452"))
            advanceTimeBy(100)
            sut.onAction(AddEditOrderAction.OnIsbnChange(ISBN))
            advanceUntilIdle()

            assertEquals(listOf(ISBN), books.lookedUp)
        }

    @Test
    fun `an answer for an ISBN no longer in the field is dropped`() =
        runTest(dispatcher) {
            val gate = CompletableDeferred<Unit>()
            val books = FakeBookRepository(mapOf(ISBN to book), gate = gate)
            val sut = viewModel(books)
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnIsbnScanned(ISBN))
            runCurrent()
            assertTrue(sut.state.value.isLookingUpBook)

            // The lookup is already under way when the field is cleared.
            sut.onAction(AddEditOrderAction.OnIsbnChange(""))
            gate.complete(Unit)
            advanceUntilIdle()

            assertEquals("", sut.state.value.title)
            assertFalse(sut.state.value.isLookingUpBook)
        }

    @Test
    fun `a failed lookup leaves the form as it was`() =
        runTest(dispatcher) {
            val sut = viewModel(FakeBookRepository(failing = true))
            advanceUntilIdle()

            sut.onAction(AddEditOrderAction.OnIsbnScanned(ISBN))
            advanceUntilIdle()

            assertEquals("", sut.state.value.title)
            assertFalse(sut.state.value.isLookingUpBook)
        }

    @Test
    fun `an order started from a scan is filled in on open`() =
        runTest(dispatcher) {
            val sut = viewModel(args = AddEditOrderArgs(initialIsbn = ISBN))
            advanceUntilIdle()

            assertEquals(book.title, sut.state.value.title)
        }

    @Test
    fun `a new order saves with the cover the lookup found`() =
        runTest(dispatcher) {
            val orders = SavingOrderRepository()
            val sut = viewModel(orders = orders)
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnIsbnScanned(ISBN))
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnStoreChange("Amazon"))
            sut.onAction(AddEditOrderAction.OnPriceChange("7"))
            sut.onAction(AddEditOrderAction.OnOrderDateChange("2026-09-01"))

            sut.onAction(AddEditOrderAction.OnSave)
            advanceUntilIdle()

            assertEquals(true, orders.saved?.hasCover)
        }

    @Test
    fun `editing an order keeps its cover until its ISBN changes`() =
        runTest(dispatcher) {
            val existing =
                Order(
                    id = "1",
                    title = "t",
                    author = "a",
                    publisher = "p",
                    store = "s",
                    price = 1.0,
                    orderDate = "2026-09-01",
                    isbn = ISBN,
                    hasCover = true,
                )
            val orders = SavingOrderRepository(existing)
            val sut =
                viewModel(books = FakeBookRepository(), orders = orders, args = AddEditOrderArgs(orderId = "1"))
            advanceUntilIdle()
            assertEquals(ISBN, sut.state.value.coverIsbn)

            sut.onAction(AddEditOrderAction.OnSave)
            advanceUntilIdle()
            assertEquals(true, orders.saved?.hasCover)

            sut.onAction(AddEditOrderAction.OnIsbnScanned(OTHER_ISBN))
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnSave)
            advanceUntilIdle()
            assertEquals(false, orders.saved?.hasCover)
        }

    @Test
    fun `an unknown book changes nothing`() =
        runTest(dispatcher) {
            val sut = viewModel(FakeBookRepository())
            advanceUntilIdle()

            sut.onAction(AddEditOrderAction.OnIsbnScanned(OTHER_ISBN))
            advanceUntilIdle()

            assertEquals("", sut.state.value.title)
            assertNull(sut.state.value.coverIsbn)
        }

    @Test
    fun `scanning a new order marks it received`() =
        runTest(dispatcher) {
            val sut = viewModel()
            advanceUntilIdle()

            sut.onAction(AddEditOrderAction.OnIsbnScanned(ISBN))
            advanceUntilIdle()

            assertEquals(OrderStatus.RECEIVED, sut.state.value.status)
        }

    @Test
    fun `an order started from a scan opens received with nothing to discard`() =
        runTest(dispatcher) {
            // Checked before the lookup lands: what it fills in counts as an edit of its own.
            val sut = viewModel(args = AddEditOrderArgs(initialIsbn = ISBN))

            assertEquals(OrderStatus.RECEIVED, sut.state.value.status)
            assertFalse(sut.state.value.isDirty)
        }

    @Test
    fun `an ISBN read off a screenshot is looked up at once and leaves the status alone`() =
        runTest(dispatcher) {
            val books = FakeBookRepository(mapOf(ISBN to book))
            val sut = viewModel(books)
            advanceUntilIdle()

            sut.onAction(AddEditOrderAction.OnIsbnRead(ISBN))
            runCurrent()

            assertEquals(listOf(ISBN), books.lookedUp)
            advanceUntilIdle()
            assertEquals(book.title, sut.state.value.title)
            assertEquals(OrderStatus.ORDERED, sut.state.value.status)
        }

    @Test
    fun `a typed ISBN leaves the status alone`() =
        runTest(dispatcher) {
            val sut = viewModel()
            advanceUntilIdle()

            sut.onAction(AddEditOrderAction.OnIsbnChange(ISBN))
            advanceUntilIdle()

            assertEquals(OrderStatus.ORDERED, sut.state.value.status)
        }

    @Test
    fun `a status the user picked survives a scan`() =
        runTest(dispatcher) {
            val sut = viewModel()
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnStatusSelected(OrderStatus.SHIPPED))

            sut.onAction(AddEditOrderAction.OnIsbnScanned(ISBN))
            advanceUntilIdle()

            assertEquals(OrderStatus.SHIPPED, sut.state.value.status)
        }

    @Test
    fun `scanning while editing leaves the status alone`() =
        runTest(dispatcher) {
            val existing =
                Order(
                    id = "1",
                    title = "t",
                    author = "a",
                    publisher = "p",
                    store = "s",
                    price = 1.0,
                    orderDate = "2026-09-01",
                    isbn = OTHER_ISBN,
                    status = OrderStatus.SHIPPED,
                )
            val sut =
                viewModel(orders = SavingOrderRepository(existing), args = AddEditOrderArgs(orderId = "1"))
            advanceUntilIdle()

            sut.onAction(AddEditOrderAction.OnIsbnScanned(ISBN))
            advanceUntilIdle()

            assertEquals(OrderStatus.SHIPPED, sut.state.value.status)
        }

    @Test
    fun `a scanned order saves as received today`() =
        runTest(dispatcher) {
            val orders = SavingOrderRepository()
            val sut = viewModel(orders = orders)
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnIsbnScanned(ISBN))
            advanceUntilIdle()
            sut.onAction(AddEditOrderAction.OnStoreChange("Amazon"))
            sut.onAction(AddEditOrderAction.OnPriceChange("7"))

            sut.onAction(AddEditOrderAction.OnSave)
            advanceUntilIdle()

            assertEquals(OrderStatus.RECEIVED, orders.saved?.status)
            assertEquals(todayIso(), orders.saved?.receivedDate)
        }

    @Test
    fun `an announced volume's ISBN is looked up on open but the order stays ordered`() =
        runTest(dispatcher) {
            val sut = viewModel(args = AddEditOrderArgs(prefill = OrderPrefill(title = "Mine", isbn = ISBN)))
            advanceUntilIdle()

            assertEquals(ISBN, sut.state.value.isbn)
            assertEquals("Mine", sut.state.value.title)
            assertEquals(ISBN, sut.state.value.coverIsbn)
            assertEquals(OrderStatus.ORDERED, sut.state.value.status)
        }
}
