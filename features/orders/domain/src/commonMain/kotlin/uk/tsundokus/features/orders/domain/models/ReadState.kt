package uk.tsundokus.features.orders.domain.models

enum class ReadState {
    WANT,
    READING,
    READ,
    ;

    fun next(): ReadState = entries[(ordinal + 1) % entries.size]

    companion object {
        fun fromName(name: String?): ReadState = entries.firstOrNull { it.name == name } ?: WANT

        val groupOrder: List<ReadState> = listOf(READING, WANT, READ)
    }
}
