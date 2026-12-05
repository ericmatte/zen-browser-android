package app.zen.android.browser

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoadCounterTest {
    @Test
    fun `a stop that arrives after the next start keeps the tab loading`() {
        val loads = LoadCounter()
        assertTrue(loads.start("t"))
        assertFalse(loads.start("t"))
        assertFalse(loads.stop("t"))
        assertTrue(loads.isLoading("t"))
        assertTrue(loads.stop("t"))
        assertFalse(loads.isLoading("t"))
    }

    @Test
    fun `a stray stop does nothing`() {
        val loads = LoadCounter()
        assertFalse(loads.stop("t"))
        assertFalse(loads.isLoading("t"))
    }

    @Test
    fun `a closed session stops loading`() {
        val loads = LoadCounter()
        loads.start("t")
        assertTrue(loads.reset("t"))
        assertFalse(loads.isLoading("t"))
        assertFalse(loads.reset("t"))
    }
}
