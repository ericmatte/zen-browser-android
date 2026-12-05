package app.zen.android.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FindScrollTest {
    @Test
    fun `the first match of a new search is brought near the top`() {
        assertEquals(1880, FindScroll.target(scrollY = 0, matchTop = 2000f, newQuery = true))
    }

    @Test
    fun `a match above the page is scrolled back to`() {
        assertEquals(380, FindScroll.target(scrollY = 1000, matchTop = -500f, newQuery = false))
    }

    @Test
    fun `a next match already near the top stays put`() {
        assertNull(FindScroll.target(scrollY = 1000, matchTop = 150f, newQuery = false))
    }

    @Test
    fun `scrolling never goes above the page`() {
        assertEquals(0, FindScroll.target(scrollY = 0, matchTop = 40f, newQuery = true))
    }
}
