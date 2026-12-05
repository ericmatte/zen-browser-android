package app.zen.android.browser

import org.junit.Assert.assertEquals
import org.junit.Test

class LoadDeadlineTest {
    @Test
    fun `a page that never paints stops spinning after the hard cap`() {
        assertEquals(1_000L + LoadDeadline.CAP_MILLIS, LoadDeadline.at(startedAt = 1_000L, paintedAt = null))
    }

    @Test
    fun `a painted page that keeps fetching stops spinning soon after the paint`() {
        assertEquals(2_000L + LoadDeadline.AFTER_PAINT_MILLIS, LoadDeadline.at(startedAt = 1_000L, paintedAt = 2_000L))
    }

    @Test
    fun `a late paint never pushes past the hard cap`() {
        assertEquals(1_000L + LoadDeadline.CAP_MILLIS, LoadDeadline.at(startedAt = 1_000L, paintedAt = 1_000L + LoadDeadline.CAP_MILLIS - 100))
    }
}
