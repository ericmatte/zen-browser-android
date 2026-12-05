package app.zen.android.browser

object UndoClose {
    /** Puts closed items back where they were; [removed] holds each item's index in the list before the close. */
    fun <T> restore(current: List<T>, removed: List<Pair<Int, T>>): List<T> {
        val result = current.toMutableList()
        removed.sortedBy { it.first }.forEach { (index, item) -> result.add(index.coerceAtMost(result.size), item) }
        return result
    }
}
