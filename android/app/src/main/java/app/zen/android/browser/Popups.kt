package app.zen.android.browser

/**
 * Which tab opened which. A sign-in window reports back to the page that opened it, so that page has to
 * stay alive for as long as the window is in use.
 */
class Popups {
    private val openers = mutableMapOf<String, String>()

    fun opened(tabId: String, by: String) {
        openers[tabId] = by
    }

    fun openerOf(tabId: String): String? = openers[tabId]

    /** Once a tab leaves memory, nothing links it to its opener any more. */
    fun closed(tabId: String) {
        openers.remove(tabId)
    }

    /** The oldest of [live] that can leave memory: never one [inUse], nor the page that opened it. */
    fun evictable(live: Collection<String>, inUse: Set<String>): String? {
        val kept = inUse + inUse.mapNotNull(openers::get)
        return live.firstOrNull { it !in kept && !isPrivateTab(it) }
    }
}
