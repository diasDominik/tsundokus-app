package uk.tsundokus.composeapp.share

// A share that arrives before the app's UI listens is kept and delivered once it does.
object ShareHandler {
    sealed interface Shared {
        data class Text(val text: String) : Shared

        data class Image(val uri: String) : Shared
    }

    private var cached: Shared? = null

    var listener: ((Shared) -> Unit)? = null
        set(value) {
            field = value
            if (value != null) {
                cached?.let(value)
                cached = null
            }
        }

    fun onShared(shared: Shared) {
        val current = listener
        if (current == null) cached = shared else current(shared)
    }
}
