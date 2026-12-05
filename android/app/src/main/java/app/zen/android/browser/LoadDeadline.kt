package app.zen.android.browser

/**
 * Some pages never report their stop: a background script or an open connection keeps them "loading".
 * The indicator follows what the person sees instead, so it ends soon after the first paint, and always by the cap.
 */
object LoadDeadline {
    const val AFTER_PAINT_MILLIS = 3_000L
    const val CAP_MILLIS = 12_000L

    fun at(startedAt: Long, paintedAt: Long?): Long =
        minOf(startedAt + CAP_MILLIS, paintedAt?.let { it + AFTER_PAINT_MILLIS } ?: Long.MAX_VALUE)
}
