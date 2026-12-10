package uk.tsundokus.features.orders.presentation.addeditorder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import tsundokuapp.features.orders.presentation.generated.resources.Res
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_add
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_author_error_required
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_author_label
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_delayed_to_error_before_order
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_delayed_to_label
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_delete
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_discard_cancel
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_discard_confirm
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_discard_message
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_discard_title
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_eta_error_before_order
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_eta_label
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_isbn_error_invalid
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_isbn_error_required
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_isbn_error_taken
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_isbn_from_image_cd
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_isbn_label
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_isbn_looking_up
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_isbn_scan_cd
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_order_date_error_required
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_order_date_label
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_price_error_required
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_price_label
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_publisher_error_required
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_publisher_label
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_received_date_error_too_early
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_received_date_label
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_release_date_label
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_save_changes
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_section_currency
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_section_reading
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_section_status
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_ship_date_error_before_order
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_ship_date_label
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_store_error_required
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_store_label
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_title_error_required
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_title_label
import tsundokuapp.features.orders.presentation.generated.resources.add_edit_order_volume_label
import tsundokuapp.features.orders.presentation.generated.resources.nav_add_order
import tsundokuapp.features.orders.presentation.generated.resources.nav_edit_order
import uk.tsundokus.core.designsystem.buttons.TsundokuButton
import uk.tsundokus.core.designsystem.buttons.TsundokuButtonStyle
import uk.tsundokus.core.designsystem.dialog.TsundokuConfirmDialog
import uk.tsundokus.core.designsystem.icon.TsundokuIcons
import uk.tsundokus.core.designsystem.preview.PreviewThemes
import uk.tsundokus.core.designsystem.spacer.HorizontalSpacer
import uk.tsundokus.core.designsystem.spacer.VerticalSpacer
import uk.tsundokus.core.designsystem.theme.TsundokuTheme
import uk.tsundokus.core.presentation.currency.CurrencyField
import uk.tsundokus.core.presentation.navigation.OverrideTopBar
import uk.tsundokus.core.presentation.navigation.TopBarAction
import uk.tsundokus.core.presentation.util.ObserveAsEvents
import uk.tsundokus.core.presentation.util.SnackbarController
import uk.tsundokus.core.presentation.util.UiText
import uk.tsundokus.core.presentation.util.isCommandOrControlPressed
import uk.tsundokus.features.orders.domain.models.Isbn
import uk.tsundokus.features.orders.domain.models.OrderStatus
import uk.tsundokus.features.orders.presentation.components.BookCover
import uk.tsundokus.features.orders.presentation.components.FadingChipRow
import uk.tsundokus.features.orders.presentation.components.OrderDateField
import uk.tsundokus.features.orders.presentation.components.OrderDeleteConfirmDialog
import uk.tsundokus.features.orders.presentation.components.ReadStateSegmented
import uk.tsundokus.features.orders.presentation.components.labelRes
import uk.tsundokus.features.orders.presentation.navigation.SharedIsbnSource
import uk.tsundokus.features.orders.presentation.scanner.IsbnReadingDialog
import uk.tsundokus.features.orders.presentation.scanner.IsbnScannerDialog
import uk.tsundokus.features.orders.presentation.scanner.ReadSharedIsbn
import uk.tsundokus.features.orders.presentation.scanner.isCameraScanningSupported
import uk.tsundokus.features.orders.presentation.scanner.rememberIsbnImagePicker
import uk.tsundokus.features.orders.presentation.scanner.rememberIsbnReading

@Composable
fun AddEditOrderRoot(
    navKey: NavKey,
    args: AddEditOrderArgs,
    onSaved: () -> Unit,
    onClose: () -> Unit,
    snackbar: SnackbarController,
    shared: SharedIsbnSource? = null,
    viewModel: AddEditOrderViewModel =
        koinViewModel(
            key = args.orderId ?: "add:${args.hashCode()}",
            parameters = { parametersOf(args) },
        ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // An ISBN read off a screenshot or out of shared text; a choice is offered when there are several.
    val isbnReading = rememberIsbnReading { isbn -> viewModel.onAction(AddEditOrderAction.OnIsbnRead(isbn)) }
    val pickImage = rememberIsbnImagePicker(isbnReading)
    ReadSharedIsbn(shared = shared, reading = isbnReading)

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            // Leave first, then hand the confirmation to the shell: the write already landed
            // locally and the server sync runs in the background, so there is nothing here to wait
            // for. Awaiting the snackbar instead would keep the form on screen for its whole
            // duration.
            is AddEditOrderEvent.Saved -> {
                onSaved()
                snackbar.show(event.message)
            }

            is AddEditOrderEvent.Deleted -> {
                onSaved()
                snackbar.show(event.message)
            }

            is AddEditOrderEvent.ShowError -> {
                snackbar.show(event.message)
            }
        }
    }

    var confirmingDiscard by remember { mutableStateOf(false) }
    val requestClose = { if (state.isDirty) confirmingDiscard = true else onClose() }

    // The declarative top bar's close button pops the back stack directly, which would drop unsaved
    // work without asking. Overriding the bar routes that same button through the guard instead.
    OverrideTopBar(
        key = navKey,
        title =
            if (state.isEdit) {
                UiText.Resource(
                    Res.string.nav_edit_order,
                )
            } else {
                UiText.Resource(Res.string.nav_add_order)
            },
        navigationAction = TopBarAction.Close,
        onNavigationClick = requestClose,
    )
    // The system back gesture pops the back stack on its own, past the ✕ above. While there is
    // something to lose it asks first, the same as the ✕ does.
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.isDirty && !confirmingDiscard,
        onBackCompleted = requestClose,
    )

    AddEditOrderScreen(
        state = state,
        onAction = viewModel::onAction,
        onPickImage = pickImage,
    )
    IsbnReadingDialog(reading = isbnReading, onPickAnother = pickImage)

    if (confirmingDiscard) {
        TsundokuConfirmDialog(
            title = stringResource(Res.string.add_edit_order_discard_title),
            message = stringResource(Res.string.add_edit_order_discard_message),
            confirmText = stringResource(Res.string.add_edit_order_discard_confirm),
            dismissText = stringResource(Res.string.add_edit_order_discard_cancel),
            onConfirm = {
                confirmingDiscard = false
                onClose()
            },
            onDismiss = { confirmingDiscard = false },
            isDestructive = true,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditOrderScreen(
    state: AddEditOrderState,
    onAction: (AddEditOrderAction) -> Unit,
    modifier: Modifier = Modifier,
    onPickImage: (() -> Unit)? = null,
) {
    // Capped and centred like the settings screens: on a desktop window these fields would
    // otherwise stretch the full width, putting a text input a thousand pixels wide on screen.
    // Ctrl/Cmd+S saves from any field, as in any other editor on a desktop or with a hardware keyboard.
    val saveShortcut =
        Modifier.onPreviewKeyEvent { event ->
            val save = event.type == KeyEventType.KeyDown && event.isCommandOrControlPressed && event.key == Key.S
            if (save) onAction(AddEditOrderAction.OnSave)
            save
        }
    Box(
        modifier = modifier.fillMaxSize().then(saveShortcut).verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier =
                Modifier
                    .widthIn(max = FORM_MAX_WIDTH)
                    .fillMaxWidth()
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AddEditOrderForm(state = state, onAction = onAction, onPickImage = onPickImage)
        }
    }
}

private val FORM_MAX_WIDTH = 600.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ColumnScope.AddEditOrderForm(
    state: AddEditOrderState,
    onAction: (AddEditOrderAction) -> Unit,
    onPickImage: (() -> Unit)?,
) {
    run {
        SectionLabel(Res.string.add_edit_order_section_status)
        // One line, so the form stays short enough to reach Add order without scrolling; the fade
        // shows the statuses past the edge, which before looked like they did not exist.
        FadingChipRow {
            OrderStatus.entries.forEach { status ->
                FilterChip(
                    selected = state.status == status,
                    onClick = { onAction(AddEditOrderAction.OnStatusSelected(status)) },
                    label = { Text(stringResource(status.labelRes)) },
                )
            }
        }

        SuggestingFormField(
            value = state.title,
            onValueChange = { onAction(AddEditOrderAction.OnTitleChange(it)) },
            label = Res.string.add_edit_order_title_label,
            field = OrderFormField.TITLE,
            state = state,
            onAction = onAction,
        )

        IsbnFormField(state = state, onAction = onAction, onPickImage = onPickImage)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SuggestingFormField(
                value = state.author,
                onValueChange = { onAction(AddEditOrderAction.OnAuthorChange(it)) },
                label = Res.string.add_edit_order_author_label,
                field = OrderFormField.AUTHOR,
                state = state,
                onAction = onAction,
                modifier = Modifier.weight(1f),
            )
            FormField(
                value = state.volume,
                onValueChange = { onAction(AddEditOrderAction.OnVolumeChange(it)) },
                label = Res.string.add_edit_order_volume_label,
                modifier = Modifier.weight(1f),
            )
        }

        SuggestingFormField(
            value = state.publisher,
            onValueChange = { onAction(AddEditOrderAction.OnPublisherChange(it)) },
            label = Res.string.add_edit_order_publisher_label,
            field = OrderFormField.PUBLISHER,
            state = state,
            onAction = onAction,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SuggestingFormField(
                value = state.store,
                onValueChange = { onAction(AddEditOrderAction.OnStoreChange(it)) },
                label = Res.string.add_edit_order_store_label,
                field = OrderFormField.STORE,
                state = state,
                onAction = onAction,
                modifier = Modifier.weight(1f),
            )
            FormField(
                value = state.price,
                onValueChange = { onAction(AddEditOrderAction.OnPriceChange(it)) },
                label = Res.string.add_edit_order_price_label,
                isError = OrderFormField.PRICE in state.errors,
                supportingText = state.errorFor(OrderFormField.PRICE),
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done,
                modifier = Modifier.weight(1f),
            )
        }

        SectionLabel(Res.string.add_edit_order_section_currency)
        CurrencyField(
            currency = state.currency,
            onSelect = { onAction(AddEditOrderAction.OnCurrencySelected(it)) },
            suggested = state.suggestedCurrencies,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OrderDateField(
                value = state.orderDate,
                onValueChange = { onAction(AddEditOrderAction.OnOrderDateChange(it)) },
                label = Res.string.add_edit_order_order_date_label,
                isError = OrderFormField.ORDER_DATE in state.errors,
                supportingText = state.errorFor(OrderFormField.ORDER_DATE),
                modifier = Modifier.weight(1f),
            )
            OrderDateField(
                value = state.releaseDate,
                onValueChange = { onAction(AddEditOrderAction.OnReleaseDateChange(it)) },
                label = Res.string.add_edit_order_release_date_label,
                modifier = Modifier.weight(1f),
            )
        }

        if (state.status == OrderStatus.SHIPPED) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OrderDateField(
                    value = state.shipDate,
                    onValueChange = { onAction(AddEditOrderAction.OnShipDateChange(it)) },
                    label = Res.string.add_edit_order_ship_date_label,
                    isError = OrderFormField.SHIP_DATE in state.errors,
                    supportingText = state.errorFor(OrderFormField.SHIP_DATE),
                    modifier = Modifier.weight(1f),
                )
                OrderDateField(
                    value = state.eta,
                    onValueChange = { onAction(AddEditOrderAction.OnEtaChange(it)) },
                    label = Res.string.add_edit_order_eta_label,
                    isError = OrderFormField.ETA in state.errors,
                    supportingText = state.errorFor(OrderFormField.ETA),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (state.status == OrderStatus.DELAYED) {
            OrderDateField(
                value = state.delayedTo,
                onValueChange = { onAction(AddEditOrderAction.OnDelayedToChange(it)) },
                label = Res.string.add_edit_order_delayed_to_label,
                isError = OrderFormField.DELAYED_TO in state.errors,
                supportingText = state.errorFor(OrderFormField.DELAYED_TO),
            )
        }

        if (state.status == OrderStatus.RECEIVED) {
            OrderDateField(
                value = state.receivedDate,
                onValueChange = { onAction(AddEditOrderAction.OnReceivedDateChange(it)) },
                label = Res.string.add_edit_order_received_date_label,
                isError = OrderFormField.RECEIVED_DATE in state.errors,
                supportingText = state.errorFor(OrderFormField.RECEIVED_DATE),
            )
        }

        SectionLabel(Res.string.add_edit_order_section_reading)
        ReadStateSegmented(
            selected = state.readState,
            onSelect = { onAction(AddEditOrderAction.OnReadStateSelected(it)) },
        )

        VerticalSpacer(8.dp)
        TsundokuButton(
            text =
                stringResource(
                    if (state.isEdit) {
                        Res.string.add_edit_order_save_changes
                    } else {
                        Res.string.add_edit_order_add
                    },
                ),
            onClick = { onAction(AddEditOrderAction.OnSave) },
            isLoading = state.isSaving,
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.isEdit) {
            VerticalSpacer(8.dp)
            var confirmingDelete by remember { mutableStateOf(false) }
            TsundokuButton(
                text = stringResource(Res.string.add_edit_order_delete),
                onClick = { confirmingDelete = true },
                style = TsundokuButtonStyle.DestructiveSecondary,
                modifier = Modifier.fillMaxWidth(),
            )
            if (confirmingDelete) {
                OrderDeleteConfirmDialog(
                    orderTitle = state.title,
                    onConfirm = {
                        confirmingDelete = false
                        onAction(AddEditOrderAction.OnDelete)
                    },
                    onDismiss = { confirmingDelete = false },
                )
            }
        }
    }
}

/** The message for a field, or null when it currently has no error. */
@Composable
private fun AddEditOrderState.errorFor(field: OrderFormField): String? =
    if (field !in errors) {
        null
    } else {
        stringResource(
            when (field) {
                OrderFormField.TITLE -> {
                    Res.string.add_edit_order_title_error_required
                }

                OrderFormField.ISBN -> {
                    when {
                        isbn.isBlank() -> Res.string.add_edit_order_isbn_error_required

                        Isbn.normalize(isbn) == null -> Res.string.add_edit_order_isbn_error_invalid

                        // A real ISBN is only ever flagged for belonging to another order.
                        else -> Res.string.add_edit_order_isbn_error_taken
                    }
                }

                OrderFormField.AUTHOR -> {
                    Res.string.add_edit_order_author_error_required
                }

                OrderFormField.PUBLISHER -> {
                    Res.string.add_edit_order_publisher_error_required
                }

                OrderFormField.STORE -> {
                    Res.string.add_edit_order_store_error_required
                }

                OrderFormField.PRICE -> {
                    Res.string.add_edit_order_price_error_required
                }

                OrderFormField.ORDER_DATE -> {
                    Res.string.add_edit_order_order_date_error_required
                }

                OrderFormField.SHIP_DATE -> {
                    Res.string.add_edit_order_ship_date_error_before_order
                }

                OrderFormField.ETA -> {
                    Res.string.add_edit_order_eta_error_before_order
                }

                OrderFormField.DELAYED_TO -> {
                    Res.string.add_edit_order_delayed_to_error_before_order
                }

                OrderFormField.RECEIVED_DATE -> {
                    Res.string.add_edit_order_received_date_error_too_early
                }
            },
        )
    }

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: StringResource,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supportingText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next,
) {
    // Next walks the text fields in order; the last one says Done, which puts the keyboard away so
    // the pickers below it are in view.
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(label)) },
        isError = isError,
        supportingText = supportingText?.let { message -> { Text(message) } },
        singleLine = true,
        keyboardOptions =
            KeyboardOptions(capitalization = capitalization, keyboardType = keyboardType, imeAction = imeAction),
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * A [FormField] that offers what the user has typed into this field before, drawn from their own
 * orders. The list is opened by the ViewModel as they type rather than by focus, so it never
 * reappears over a field they have already answered.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SuggestingFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: StringResource,
    field: OrderFormField,
    state: AddEditOrderState,
    onAction: (AddEditOrderAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val suggestions = if (state.suggestionField == field) state.suggestions else emptyList()
    val expanded = suggestions.isNotEmpty()

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { open -> if (!open) onAction(AddEditOrderAction.OnSuggestionsDismissed) },
        modifier = modifier,
    ) {
        FormField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            isError = field in state.errors,
            supportingText = state.errorFor(field),
            // Titles, names, publishers and shops are all proper nouns.
            capitalization = KeyboardCapitalization.Words,
            // PrimaryEditable keeps the keyboard up and the caret in the field while the list is
            // open, so the user can keep typing to narrow it instead of having to dismiss it.
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onAction(AddEditOrderAction.OnSuggestionsDismissed) },
        ) {
            suggestions.forEach { suggestion ->
                DropdownMenuItem(
                    text = { Text(suggestion) },
                    onClick = { onAction(AddEditOrderAction.OnSuggestionSelected(suggestion)) },
                )
            }
        }
    }
}

/**
 * The ISBN, typed, read off the barcode, or read off a screenshot of the order. The scan and
 * screenshot buttons only appear where the platform can do that; everywhere else the field is typed
 * into (a USB barcode scanner types too).
 */
@Composable
private fun IsbnFormField(
    state: AddEditOrderState,
    onAction: (AddEditOrderAction) -> Unit,
    onPickImage: (() -> Unit)?,
) {
    var scanning by remember { mutableStateOf(false) }
    val canScan = remember { isCameraScanningSupported() }
    val coverIsbn = state.coverIsbn?.takeIf { it == Isbn.normalize(state.isbn) }

    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IsbnTextField(
            state = state,
            onAction = onAction,
            canScan = canScan,
            onScan = { scanning = true },
            onPickImage = onPickImage,
            modifier = Modifier.weight(1f),
        )
        // The looked-up book's cover, so it is plain at a glance that the right book was found.
        if (coverIsbn != null) BookCover(isbn = coverIsbn, width = 44.dp)
    }

    if (scanning) {
        IsbnScannerDialog(
            onIsbn = { isbn ->
                scanning = false
                onAction(AddEditOrderAction.OnIsbnScanned(isbn))
            },
            onDismiss = { scanning = false },
            onIsbnRead = { isbn ->
                scanning = false
                onAction(AddEditOrderAction.OnIsbnRead(isbn))
            },
        )
    }
}

@Composable
private fun IsbnTextField(
    state: AddEditOrderState,
    onAction: (AddEditOrderAction) -> Unit,
    canScan: Boolean,
    onScan: () -> Unit,
    onPickImage: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val hasButton = canScan || onPickImage != null
    val lookingUpLabel = stringResource(Res.string.add_edit_order_isbn_looking_up)
    OutlinedTextField(
        value = state.isbn,
        onValueChange = { onAction(AddEditOrderAction.OnIsbnChange(it)) },
        label = { Text(stringResource(Res.string.add_edit_order_isbn_label)) },
        isError = OrderFormField.ISBN in state.errors,
        supportingText = state.errorFor(OrderFormField.ISBN)?.let { message -> { Text(message) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
        trailingIcon =
            if (hasButton || state.isLookingUpBook) {
                {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state.isLookingUpBook) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier =
                                    Modifier.size(16.dp).semantics {
                                        contentDescription = lookingUpLabel
                                    },
                            )
                        }
                        if (onPickImage != null) {
                            IconButton(onClick = onPickImage) {
                                Icon(
                                    imageVector = TsundokuIcons.ImageSearch,
                                    contentDescription =
                                        stringResource(
                                            Res.string.add_edit_order_isbn_from_image_cd,
                                        ),
                                )
                            }
                        }
                        if (canScan) {
                            IconButton(onClick = onScan) {
                                Icon(
                                    imageVector = TsundokuIcons.BarcodeScanner,
                                    contentDescription = stringResource(Res.string.add_edit_order_isbn_scan_cd),
                                )
                            }
                        }
                        if (!hasButton) HorizontalSpacer(12.dp)
                    }
                }
            } else {
                null
            },
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun SectionLabel(text: StringResource) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
    )
}

@PreviewThemes
@Composable
private fun AddEditOrderScreenPreview() {
    TsundokuTheme {
        Surface {
            AddEditOrderScreen(
                state =
                    AddEditOrderState(
                        title = "Chainsaw Man",
                        isbn = "9784088820453",
                        author = "Tatsuki Fujimoto",
                        volume = "Vol. 12",
                        store = "Amazon",
                        price = "12.99",
                        status = OrderStatus.SHIPPED,
                        eta = "2026-07-02",
                    ),
                onAction = {},
            )
        }
    }
}
