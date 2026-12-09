package org.jetbrains.amper.ktor
import java.time.LocalDateTime

fun nextLecture(lectures: List<Lecture>, now: LocalDateTime): Lecture? {
    val upcoming = lectures.filter { it.date.atTime(it.start).isAfter(now) }
    return upcoming.minByOrNull { it.date.atTime(it.start) }
}