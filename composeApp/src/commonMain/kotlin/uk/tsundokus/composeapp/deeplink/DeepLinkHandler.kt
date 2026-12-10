package uk.tsundokus.composeapp.deeplink

/** A URI that arrives before a listener is set is cached and delivered once one registers. */
object DeepLinkHandler {
    private var cached: String? = null

    var listener: ((uri: String) -> Unit)? = null
        set(value) {
            field = value
            if (value != null) {
                cached?.let { value.invoke(it) }
                cached = null
            }
        }

    fun onDeepLink(uri: String) {
        cached = uri
        listener?.let {
            it.invoke(uri)
            cached = null
        }
    }
}

