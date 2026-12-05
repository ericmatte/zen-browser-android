package app.zen.android.ui

import androidx.compose.ui.unit.Constraints
import org.junit.Test

class WholeListTest {
    @Test
    fun `the sidebar list bound fits in layout constraints on the densest screens`() {
        val px = (WholeList.value * 4f).toInt()
        Constraints(maxWidth = 1440, maxHeight = px)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `the old bound crashed on a common phone density`() {
        Constraints(maxWidth = 1080, maxHeight = (100_000 * 2.625f).toInt())
    }
}
