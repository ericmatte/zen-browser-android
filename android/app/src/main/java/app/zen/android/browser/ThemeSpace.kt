package app.zen.android.browser

/** Which space colours the app. */
object ThemeSpace {
    /**
     * A temporary tab belongs to no space: it takes the space chosen in Settings, or by default the space
     * used last. Any other tab takes the space used last, which showing a pinned tab already sets to its own.
     */
    fun pick(temporaryTabShown: Boolean, chosenForTemporary: String?, lastUsed: String?, spaces: List<String>): String? {
        if (temporaryTabShown && chosenForTemporary in spaces) return chosenForTemporary
        return lastUsed?.takeIf { it in spaces } ?: spaces.firstOrNull()
    }
}
