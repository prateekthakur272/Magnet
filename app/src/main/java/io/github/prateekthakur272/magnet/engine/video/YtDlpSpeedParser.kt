package io.github.prateekthakur272.magnet.engine.video

object YtDlpSpeedParser {

    private val speedRegex = Regex("""(\d+(?:\.\d+)?)\s*(B|KiB|MiB|GiB|KB|MB|GB)/s""", RegexOption.IGNORE_CASE)

    fun parseBytesPerSec(line: String?): Long {
        if (line.isNullOrBlank()) return 0L
        val match = speedRegex.find(line) ?: return 0L
        val value = match.groupValues[1].toDoubleOrNull() ?: return 0L
        val multiplier = when (match.groupValues[2].lowercase()) {
            "b" -> 1.0
            "kib" -> 1024.0
            "mib" -> 1024.0 * 1024.0
            "gib" -> 1024.0 * 1024.0 * 1024.0
            "kb" -> 1000.0
            "mb" -> 1000.0 * 1000.0
            "gb" -> 1000.0 * 1000.0 * 1000.0
            else -> 1.0
        }
        return (value * multiplier).toLong().coerceAtLeast(0L)
    }
}
