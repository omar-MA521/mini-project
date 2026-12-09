package org.jetbrains.amper.ktor
import java.time.LocalDate
import java.time.LocalTime

data class Lecture(
    val module: String,
    val date: LocalDate,
    val start: LocalTime,
    val end: LocalTime,
    val location: String,
)