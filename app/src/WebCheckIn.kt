package org.jetbrains.amper.ktor

import java.time.LocalDateTime
import java.io.File

fun checkableLectures(lectures: List<Lecture>, now: LocalDateTime): List<Lecture> {

    return lectures.filter {it.date == now.toLocalDate()}.sortedBy {it.start}

}

fun checkInRow(lecture: Lecture, checkedInAt: LocalDateTime): String {
    return "${lecture.module},${lecture.date},${lecture.start},${lecture.location},${checkedInAt}"
}


fun saveCheckIn(path: String, row: String) {
    // append row + new line to file at path
    File(path).appendText(row + "\n")
}

// The reasons a student can give for a web check-in
val WEB_CHECK_IN_REASONS = listOf(
    "Battery died or forgot phone",
    "No smartphone (long-term)",
    "Accessibility issue",
    "Uni Leeds app or QR code not working",
    "No QR code in room",
    "Other"
)

// The lecture a web check-in is for: only lectures that are on today can be checked in
fun webCheckInLecture(lectures: List<Lecture>, key: String?, now: LocalDateTime): Lecture? {
    if (key.isNullOrBlank()) return null
    val parts = key.split("|")
    if (parts.size < 3) return null
    return checkableLectures(lectures, now).firstOrNull {
        it.module == parts[0] && it.date.toString() == parts[1] && it.start.toString() == parts[2]
    }
}

// Records a web check-in with its reason. Returns false when that session is already recorded.
fun saveWebCheckIn(path: String, lecture: Lecture, reason: String, details: String, now: LocalDateTime): Boolean {
    val alreadyIn = (lecture.module to lecture.date.toString()) in loadCheckIns(path)
    if (alreadyIn) return false
    val recorded = if (reason == "Other" && details.isNotBlank()) "$reason - $details" else reason
    saveCheckIn(path, "${checkInRow(lecture, now)},$recorded")
    return true
}
