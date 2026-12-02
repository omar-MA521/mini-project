package org.jetbrains.amper.ktor
import java.io.File
import java.time.LocalDate
import java.time.LocalTime



fun loadLectures(path: String): List<Lecture> {
    val lines = File(path).readLines()
    val rows = lines.drop(1)
    return rows.map { row ->
        val parts = row.split (",")
        Lecture(
            parts[0],
            LocalDate.parse(parts[1]),
            LocalTime.parse(parts[2]),
            LocalTime.parse(parts[3]),
            parts[4]


        )
    }
}
