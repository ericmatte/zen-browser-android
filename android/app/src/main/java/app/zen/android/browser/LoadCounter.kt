package app.zen.android.browser

/**
 * Gecko can report a new page start before the previous load's stop (redirects, a link tapped mid-load),
 * so a single flag would drop to "done" while the new page still loads. Each start is matched by its stop.
 */
class LoadCounter {
    private val inFlight = mutableMapOf<String, Int>()

    fun isLoading(tabId: String) = (inFlight[tabId] ?: 0) > 0

    /** Returns true when the tab just started loading. */
    fun start(tabId: String): Boolean {
        val before = inFlight[tabId] ?: 0
        inFlight[tabId] = before + 1
        return before == 0
    }

    /** Returns true when the tab just finished loading. */
    fun stop(tabId: String): Boolean {
        val before = inFlight[tabId] ?: return false
        if (before <= 1) inFlight.remove(tabId) else inFlight[tabId] = before - 1
        return before == 1
    }

    /** Returns true when the tab was loading. */
    fun reset(tabId: String): Boolean = inFlight.remove(tabId) != null
}
