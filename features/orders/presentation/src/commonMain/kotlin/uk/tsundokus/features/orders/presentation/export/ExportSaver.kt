package uk.tsundokus.features.orders.presentation.export

import androidx.compose.runtime.Composable
import uk.tsundokus.features.orders.domain.export.ExportedFile

sealed interface ExportSaveResult {
    data class Saved(val fileName: String) : ExportSaveResult

    data object Cancelled : ExportSaveResult

    data object Failed : ExportSaveResult
}

fun interface ExportSaver {
    suspend fun save(file: ExportedFile): ExportSaveResult
}

@Composable
expect fun rememberExportSaver(): ExportSaver
