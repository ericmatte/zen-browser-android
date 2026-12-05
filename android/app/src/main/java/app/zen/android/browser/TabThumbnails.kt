package app.zen.android.browser

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

/** Small pictures of temporary tabs for the sidebar, one file per tab. Never for private tabs. */
class TabThumbnails(private val dir: File) {
    private fun file(tabId: String) = File(dir, tabId.replace(Regex("[^A-Za-z0-9_-]"), "_") + ".webp")

    /** [small] comes from [shrink]. */
    fun save(tabId: String, small: Bitmap) {
        if (isPrivateTab(tabId)) return
        dir.mkdirs()
        val tmp = File(dir, "${file(tabId).name}.tmp")
        tmp.outputStream().use { small.compress(Bitmap.CompressFormat.WEBP_LOSSY, 70, it) }
        tmp.renameTo(file(tabId))
    }

    fun load(tabId: String): Bitmap? = file(tabId).takeIf { it.exists() }?.let { runCatching { BitmapFactory.decodeFile(it.path) }.getOrNull() }

    fun delete(tabId: String) {
        file(tabId).delete()
    }

    companion object {
        private const val WIDTH = 240

        /** A sidebar-sized copy, made before the screen capture is recycled; the top of the page is what identifies it. */
        fun shrink(page: Bitmap): Bitmap? {
            if (page.width == 0) return null
            val height = (page.height * WIDTH / page.width.toFloat()).toInt().coerceIn(1, WIDTH * 2)
            return Bitmap.createScaledBitmap(page, WIDTH, height, true)
        }
    }
}
