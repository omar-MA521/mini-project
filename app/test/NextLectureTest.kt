package org.jetbrains.amper.ktor

import io.kotest.core.spec.style.FreeSpec
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import io.kotest.matchers.shouldBe


class NextLectureTest : FreeSpec({
// this test ensures that the program is returning the next earliest lecture compared to the local current time
    "returns earliest lecture" {   //
        val comp2850 = Lecture("COMP2850", LocalDate.of(2026, 12, 11), LocalTime.of(9, 0), LocalTime.of(11,0), "Chemistry LT A (2.15)")
        val comp2870 = Lecture("COMP2870", LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11,0), "Chemistry LT A (2.15)")
        val comp2860 = Lecture("COMP2860", LocalDate.of(2026, 12, 10), LocalTime.of(11, 0), LocalTime.of(13,0), "EC Stoner (8.06)")

        //making the list backwards/unordered, ensures that the program is sorting the
        val lectures = listOf(comp2850, comp2860, comp2870)

        //fixed "now" time
        val now = LocalDateTime.of(2026, 12, 1, 11, 0)
        val result = nextLecture(lectures, now)
        result shouldBe comp2870


    }
// ensures that the widget is correctly cycling through lectures (displays
    "skips a already started lecture" {   //
        val comp2850 = Lecture("COMP2850", LocalDate.of(2026, 12, 11), LocalTime.of(9, 0), LocalTime.of(11,0), "Chemistry LT A (2.15)")
        val comp2870 = Lecture("COMP2870", LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11,0), "Chemistry LT A (2.15)")
        val comp2860 = Lecture("COMP2860", LocalDate.of(2026, 12, 10), LocalTime.of(11, 0), LocalTime.of(13,0), "EC Stoner (8.06)")

        //making the list backwards/unordered, ensures that the program is sorting the
        val lectures = listOf(comp2850, comp2860, comp2870)

            //fixed "now" time
            val now = LocalDateTime.of(2026, 12, 10, 10, 0)
            val result = nextLecture(lectures, now)
            result shouldBe comp2860


        }

    //ensures that the widget returns null when there are no lectures left
    "returns null when no lectures are left" {   //
        val comp2850 = Lecture("COMP2850", LocalDate.of(2026, 12, 11), LocalTime.of(9, 0), LocalTime.of(11,0), "Chemistry LT A (2.15)")
        val comp2870 = Lecture("COMP2870", LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11,0), "Chemistry LT A (2.15)")
        val comp2860 = Lecture("COMP2860", LocalDate.of(2026, 12, 10), LocalTime.of(11, 0), LocalTime.of(13,0), "EC Stoner (8.06)")

        //making the list backwards/unordered, ensures that the program is sorting the
        val lectures = listOf(comp2850, comp2860, comp2870)

        //fixed "now" time
        val now = LocalDateTime.of(2026, 12, 12, 9, 0)
        val result = nextLecture(lectures, now)
        result shouldBe null


        }
})
