package uk.tsundokus.features.orders.domain.export

enum class ExportFormat(
    val extension: String,
    val mimeType: String,
) {
    CSV("csv", "text/csv"),

    JSON("json", "application/json"),
}

class ExportedFile(
    val baseName: String,
    val format: ExportFormat,
    val bytes: ByteArray,
) {
    val fileName: String get() = "$baseName.${format.extension}"
}

interface OrdersExporter {
    suspend fun export(format: ExportFormat): ExportedFile
}
