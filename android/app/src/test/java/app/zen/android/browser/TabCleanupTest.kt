package app.zen.android.browser

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class TabCleanupTest {
    private val hour = 3_600_000L
    private val zone = ZoneId.of("America/Toronto")

    private fun at(day: Int, h: Int) = LocalDateTime.of(2026, 12, day, h, 0).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun `only idle unpinned tabs opened on the phone are closed`() {
        val expired = TabCleanupRule.expired(
            unpinned = listOf("old", "fresh", "desktop", "active"),
            openedHere = setOf("old", "fresh", "active"),
            lastSeen = mapOf("old" to 0L, "fresh" to 11 * hour, "active" to 0L, "desktop" to 0L),
            active = "active",
            cutoff = 1 * hour,
        )
        assertEquals(listOf("old"), expired)
    }

    @Test
    fun `a tab never stamped is kept until it is`() {
        val expired = TabCleanupRule.expired(listOf("t"), setOf("t"), emptyMap(), "other", cutoff = 100 * hour)
        assertEquals(emptyList<String>(), expired)
    }

    @Test
    fun `next day closes tabs last seen before midnight, even after a restart`() {
        val cutoff = TabCleanupRule.cutoff(at(6, 8), idleHours = null, zone = zone)
        val seen = mapOf("yesterday" to at(5, 23), "today" to at(6, 7))
        assertEquals(listOf("yesterday"), TabCleanupRule.expired(listOf("yesterday", "today"), setOf("yesterday", "today"), seen, "x", cutoff))
    }

    @Test
    fun `hour based cutoff counts back from now`() {
        assertEquals(at(6, 8) - 12 * hour, TabCleanupRule.cutoff(at(6, 8), idleHours = 12, zone = zone))
    }

    @Test
    fun `last seen times survive a round trip`() {
        val seen = mapOf("a" to 1L, "b" to 22L)
        assertEquals(seen, TabCleanupRule.decode(TabCleanupRule.encode(seen)))
        assertEquals(emptyMap<String, Long>(), TabCleanupRule.decode(null))
    }
}
