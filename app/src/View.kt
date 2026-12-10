package org.jetbrains.amper.ktor

import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// Pebble's {% if x %} only accepts Boolean, String or Number, not objects.
// Views that templates test with {% if x %} extend this, so they count as true
// (non-zero) while still exposing their properties, e.g. {{ x.title }}.
abstract class Truthy : Number() {
    override fun toInt(): Int = 1
    override fun toLong(): Long = 1L
    override fun toDouble(): Double = 1.0
    override fun toFloat(): Float = 1.0f
    override fun toShort(): Short = 1
    override fun toByte(): Byte = 1
}

class NextLectureView(
    val module: String,
    val title: String,
    val `when`: String,
    val room: String
) : Truthy()

class ResultView(
    val status: String,
    val title: String,
    val message: String
) : Truthy()

data class ModuleView(
    val code: String, val title: String, val percent: Int,
    val low: Boolean, val attended: Int, val held: Int
)

data class SessionView(
    val module: String, val title: String, val room: String,
    val date: String, val time: String, val attended: Boolean
)

data class HistoryView(val room: String, val date: String, val time: String)

fun loadModuleTitles(path: String): Map<String, String> {
    val file = File(path)
    if (!file.exists()) return emptyMap()
    return file.readLines().drop(1).filter { it.isNotBlank() }.associate {
        val parts = it.split(",", limit = 2)
        parts[0].trim() to parts[1].trim()
    }
}

// Set of (module, date) pairs the student has checked in to
fun loadCheckIns(path: String): Set<Pair<String, String>> {
    val file = File(path)
    if (!file.exists()) return emptySet()
    return file.readLines().drop(1).filter { it.isNotBlank() }.map {
        val parts = it.split(",")
        parts[0] to parts[1]
    }.toSet()
}

// Only lectures that have already finished count towards attendance
fun attendanceViews(
    lectures: List<Lecture>,
    checkIns: Set<Pair<String, String>>,
    titles: Map<String, String>,
    now: LocalDateTime
): Pair<List<ModuleView>, List<SessionView>> {
    val past = lectures.filter { it.date.atTime(it.end).isBefore(now) }

    val sessions = past.sortedByDescending { it.date.atTime(it.start) }.map {
        SessionView(
            it.module, titles[it.module] ?: "", it.location,
            it.date.toString(), "${it.start}-${it.end}",
            (it.module to it.date.toString()) in checkIns
        )
    }

    val modules = past.groupBy { it.module }.map { (module, items) ->
        val attended = items.count { (module to it.date.toString()) in checkIns }
        val percent = attended * 100 / items.size
        ModuleView(module, titles[module] ?: "", percent, percent < 70, attended, items.size)
    }.sortedBy { it.code }

    return modules to sessions
}

fun nextLectureView(
    lectures: List<Lecture>,
    titles: Map<String, String>,
    now: LocalDateTime
): NextLectureView? {
    val lecture = nextLecture(lectures, now) ?: return null
    val day = lecture.date.format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH))
    return NextLectureView(
        module = lecture.module,
        title = titles[lecture.module] ?: "",
        `when` = "$day, ${lecture.start}",
        room = lecture.location
    )
}

fun toView(result: CheckResult): ResultView = ResultView(
    status = if (result.status == CheckStatus.CORRECT) "success" else "warning",
    title = when (result.status) {
        CheckStatus.CORRECT -> "Checked in"
        CheckStatus.WRONG_ROOM -> "Wrong room"
        CheckStatus.NO_LECTURE -> "No lecture right now"
        CheckStatus.INVALID_QR -> "Invalid code"
    },
    message = result.message
)

// Newest first
fun checkInHistory(path: String): List<HistoryView> {
    val file = File(path)
    if (!file.exists()) return emptyList()
    return file.readLines().drop(1).filter { it.isNotBlank() }.map {
        val p = it.split(",")
        HistoryView(
            room = p[3],
            date = p[1],
            time = LocalDateTime.parse(p[4]).toLocalTime().withSecond(0).withNano(0).toString()
        )
    }.reversed()
}