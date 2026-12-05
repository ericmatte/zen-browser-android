package app.zen.android.browser

import org.junit.Assert.assertEquals
import org.junit.Test

class UndoCloseTest {
    @Test
    fun `an archived tab comes back at its place`() {
        assertEquals(listOf("a", "b", "c"), UndoClose.restore(listOf("a", "c"), listOf(1 to "b")))
    }

    @Test
    fun `a cleared list comes back in order`() {
        assertEquals(listOf("a", "b", "c"), UndoClose.restore(emptyList(), listOf(2 to "c", 0 to "a", 1 to "b")))
    }

    @Test
    fun `tabs opened meanwhile stay, and positions past the end append`() {
        assertEquals(listOf("a", "new", "b"), UndoClose.restore(listOf("a", "new"), listOf(5 to "b")))
    }
}
