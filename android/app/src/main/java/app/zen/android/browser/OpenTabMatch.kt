package app.zen.android.browser

import app.zen.android.sync.TabItem

/**
 * Typing a site already open (its address, or just its name) and pressing Go switches to that tab
 * instead of opening a second copy, like the "Switch to Tab" result it matches.
 */
object OpenTabMatch {
    fun find(input: String, tabs: List<TabItem>): TabItem? {
        val typed = bare(input.trim().lowercase())
        if (typed.isEmpty() || typed.contains(' ')) return null
        return tabs.firstOrNull { tab ->
            val address = bare(tab.url.lowercase())
            val host = address.substringBefore('/')
            address == typed || host == typed || host.substringBefore('.') == typed
        }
    }

    private fun bare(url: String) = url.removePrefix("https://").removePrefix("http://").removePrefix("www.").trimEnd('/')
}
