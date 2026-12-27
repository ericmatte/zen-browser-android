package app.zen.android.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PopupsTest {
    private val popups = Popups()

    @Test
    fun `the page behind a sign-in window stays in memory`() {
        popups.opened("google", by = "claude")
        assertEquals("other", popups.evictable(listOf("claude", "other", "google"), inUse = setOf("google")))
        assertNull(popups.evictable(listOf("claude", "google"), inUse = setOf("google")))
    }

    @Test
    fun `an opener can go once its window is no longer in use`() {
        popups.opened("google", by = "claude")
        assertEquals("claude", popups.evictable(listOf("claude", "google", "mail"), inUse = setOf("mail")))
    }

    @Test
    fun `a closed window forgets its opener`() {
        popups.opened("google", by = "claude")
        popups.closed("google")
        assertNull(popups.openerOf("google"))
        assertEquals("claude", popups.evictable(listOf("claude", "google"), inUse = setOf("google")))
    }

    @Test
    fun `private tabs are never evicted`() {
        assertNull(popups.evictable(listOf(PRIVATE_PREFIX + "a"), inUse = emptySet()))
    }
}
