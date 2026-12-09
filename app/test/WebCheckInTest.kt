package org.jetbrains.amper.ktor

import io.kotest.core.spec.style.FreeSpec
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import io.kotest.matchers.shouldBe

class WebCheckInTest : FreeSpec({
    "returns todays lectures sorted by start time" {
        val late = Lecture("COMP2860", LocalDate.of(2026, 12, 10), LocalTime.of(11, 0), LocalTime.of(13, 0), "EC Stoner (8.06)")
        val early = Lecture("COMP2870", LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0), "Chemistry LT A (2.15)")
        val otherDay = Lecture("COMP2850", LocalDate.of(2026, 12, 11), LocalTime.of(9, 0), LocalTime.of(11, 0), "Chemistry LT A (2.15)")

        // out of order lectures
        val lectures = listOf(late, otherDay, early)

        //assuming user is now at home and doing web check in in the evening
        val now = LocalDateTime.of(2026, 12, 10, 20, 0)
        val result = checkableLectures(lectures, now)
        result shouldBe listOf(early, late)
    }
    "returns an empty list when there were no lectures today" {
        val late = Lecture("COMP2860", LocalDate.of(2026, 12, 10), LocalTime.of(11, 0), LocalTime.of(13, 0), "EC Stoner (8.06)")
        val early = Lecture("COMP2870", LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0), "Chemistry LT A (2.15)")
        val otherDay = Lecture("COMP2850", LocalDate.of(2026, 12, 11), LocalTime.of(9, 0), LocalTime.of(11, 0), "Chemistry LT A (2.15)")

        val lectures = listOf(late, otherDay, early)
        //returns empty list if there are no lectures today
        val now = LocalDateTime.of(2026, 12, 12, 20, 0)
        val result = checkableLectures(lectures, now)
        result shouldBe emptyList()
    }
    "checkInRow builds CSV line in the right order" {
        val lecture = Lecture("COMP2870", LocalDate.of(2026,12,10), LocalTime.of(9,0), LocalTime.of(11, 0), "Chemistry LT A (2.15)")
        val checkedInAt = LocalDateTime.of(2026, 12, 10, 20, 0)

        val result = checkInRow(lecture, checkedInAt)
        result shouldBe "COMP2870,2026-12-10,09:00,Chemistry LT A (2.15),2026-12-10T20:00"

    }
})