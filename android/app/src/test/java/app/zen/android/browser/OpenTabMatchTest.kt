package app.zen.android.browser

import app.zen.android.sync.TabItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OpenTabMatchTest {
    private val youtube = TabItem("y", "https://www.youtube.com/", "YouTube", false)
    private val docs = TabItem("d", "https://github.com/ericmatte/zen", "zen", false)
    private val tabs = listOf(docs, youtube)

    @Test
    fun `a site name switches to its open tab`() {
        assertEquals(youtube, OpenTabMatch.find("youtube", tabs))
        assertEquals(youtube, OpenTabMatch.find("YouTube.com", tabs))
        assertEquals(youtube, OpenTabMatch.find("https://youtube.com/", tabs))
    }

    @Test
    fun `a full address matches a deep tab`() {
        assertEquals(docs, OpenTabMatch.find("github.com/ericmatte/zen", tabs))
    }

    @Test
    fun `a search or an unknown site opens normally`() {
        assertNull(OpenTabMatch.find("youtube music", tabs))
        assertNull(OpenTabMatch.find("you", tabs))
        assertNull(OpenTabMatch.find("", tabs))
    }
}
