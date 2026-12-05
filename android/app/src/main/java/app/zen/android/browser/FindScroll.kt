package app.zen.android.browser

/**
 * GeckoView selects a find match without always scrolling to it on phones (the keyboard and the bar
 * cover the bottom of the page), so the app scrolls the match to near the top itself.
 */
object FindScroll {
    private const val MARGIN = 120

    /** The page scroll that brings a match at [matchTop] (client CSS pixels) into view, or null to stay put. */
    fun target(scrollY: Int, matchTop: Float, newQuery: Boolean): Int? {
        if (!newQuery && matchTop in 0f..MARGIN * 2f) return null
        return (scrollY + matchTop.toInt() - MARGIN).coerceAtLeast(0)
    }
}
