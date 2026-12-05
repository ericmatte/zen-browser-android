package app.zen.android.browser

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeSpaceTest {
    private val spaces = listOf("perso", "work")

    @Test
    fun `a temporary tab takes the space chosen in settings`() {
        assertEquals("work", ThemeSpace.pick(true, "work", "perso", spaces))
    }

    @Test
    fun `by default a temporary tab keeps the space used last`() {
        assertEquals("perso", ThemeSpace.pick(true, null, "perso", spaces))
    }

    @Test
    fun `a pinned tab ignores the temporary choice`() {
        assertEquals("perso", ThemeSpace.pick(false, "work", "perso", spaces))
    }

    @Test
    fun `a deleted space falls back`() {
        assertEquals("perso", ThemeSpace.pick(true, "gone", "perso", spaces))
        assertEquals("perso", ThemeSpace.pick(false, null, "gone", spaces))
        assertEquals(null, ThemeSpace.pick(false, null, null, emptyList()))
    }
}
