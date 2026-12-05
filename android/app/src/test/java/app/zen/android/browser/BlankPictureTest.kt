package app.zen.android.browser

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlankPictureTest {
    @Test
    fun `a capture taken before the first paint is one flat colour`() {
        assertTrue(BlankPicture.isBlank(IntArray(64) { 0xFF000000.toInt() }))
        assertTrue(BlankPicture.isBlank(IntArray(64) { if (it == 3) 0xFF020202.toInt() else 0xFF000000.toInt() }))
    }

    @Test
    fun `a painted page has some contrast`() {
        assertFalse(BlankPicture.isBlank(IntArray(64) { if (it % 9 == 0) 0xFF202124.toInt() else 0xFFFFFFFF.toInt() }))
    }

    @Test
    fun `no pixels is blank`() {
        assertTrue(BlankPicture.isBlank(IntArray(0)))
    }
}
