package core.data

private val lrcPattern = Regex("""\[(\d{1,2}):(\d{1,2})(?:[.:](\d{1,3}))?]([\s\S]*)""")

fun parseLrc(lrc: String): List<LyricLine> =
    lrc.lineSequence()
        .mapNotNull { line ->
            val match = lrcPattern.matchEntire(line.trim()) ?: return@mapNotNull null
            val minutes = match.groupValues[1].toDoubleOrNull() ?: return@mapNotNull null
            val seconds = match.groupValues[2].toDoubleOrNull() ?: return@mapNotNull null
            val fraction = match.groupValues[3]
            val fractionSeconds = if (fraction.isEmpty()) 0.0 else fraction.toDoubleOrNull()?.let {
                it / when (fraction.length) {
                    1 -> 10.0
                    2 -> 100.0
                    else -> 1000.0
                }
            } ?: 0.0
            LyricLine(minutes * 60.0 + seconds + fractionSeconds, match.groupValues[4].trim())
        }
        .filter { it.text.isNotBlank() }
        .sortedBy { it.time }
        .toList()

fun activeLyricIndex(lines: List<LyricLine>, positionMs: Long): Int {
    if (lines.isEmpty()) return -1
    val positionSeconds = positionMs / 1000.0
    var active = -1
    for (i in lines.indices) {
        if (lines[i].time <= positionSeconds) active = i else break
    }
    return active
}
