package app.zen.android.browser

import java.time.Instant
import java.time.ZoneId

/**
 * Unpinned tabs the phone opened and has not shown since [cutoff] are closed,
 * like desktop's ephemeral tabs. Tabs opened on another device are left alone:
 * closing them here would also close them on that device.
 */
object TabCleanupRule {
    fun expired(
        unpinned: Collection<String>,
        openedHere: Set<String>,
        lastSeen: Map<String, Long>,
        active: String,
        cutoff: Long,
    ): List<String> = unpinned.filter { id ->
        val seen = lastSeen[id]
        id != active && id in openedHere && seen != null && seen < cutoff
    }

    /** Tabs last shown before this moment expire: [idleHours] ago, or the start of today when null. */
    fun cutoff(now: Long, idleHours: Long?, zone: ZoneId = ZoneId.systemDefault()): Long =
        if (idleHours != null) {
            now - idleHours * 3_600_000
        } else {
            Instant.ofEpochMilli(now).atZone(zone).toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli()
        }

    fun encode(seen: Map<String, Long>): String = seen.entries.joinToString(",") { "${it.key}=${it.value}" }

    fun decode(text: String?): MutableMap<String, Long> = text.orEmpty().split(',').mapNotNull { entry ->
        val id = entry.substringBefore('=', "")
        val at = entry.substringAfter('=', "").toLongOrNull()
        if (id.isEmpty() || at == null) null else id to at
    }.toMap(mutableMapOf())
}
