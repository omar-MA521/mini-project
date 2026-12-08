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