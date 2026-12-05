package app.zen.android.browser

import android.graphics.Bitmap

/**
 * Gecko answers a capture with a flat frame until the page has painted (and
 * while the app is leaving the screen). Such a picture is worse than none:
 * the sidebar and the launch screen would show it as a black page.
 */
object BlankPicture {
    private const val TOLERANCE = 12
    private const val GRID = 8

    fun isBlank(pixels: IntArray): Boolean {
        if (pixels.isEmpty()) return true
        val first = pixels[0]
        return pixels.all { channelGap(it, first) <= TOLERANCE }
    }

    fun isBlank(bitmap: Bitmap): Boolean {
        if (bitmap.width == 0 || bitmap.height == 0) return true
        val samples = IntArray(GRID * GRID) { i ->
            bitmap.getPixel((i % GRID) * (bitmap.width - 1) / (GRID - 1), (i / GRID) * (bitmap.height - 1) / (GRID - 1))
        }
        return isBlank(samples)
    }

    private fun channelGap(a: Int, b: Int): Int =
        maxOf(kotlin.math.abs((a shr 16 and 0xFF) - (b shr 16 and 0xFF)), kotlin.math.abs((a shr 8 and 0xFF) - (b shr 8 and 0xFF)), kotlin.math.abs((a and 0xFF) - (b and 0xFF)))
}
