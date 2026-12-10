package org.jetbrains.amper.ktor

import java.io.File
import java.time.LocalDateTime

enum class CheckStatus { CORRECT, WRONG_ROOM, NO_LECTURE, INVALID_QR }

data class CheckResult(
    val status: CheckStatus,
    val message: String,
    val scannedRoom: String? = null,
    val expectedRoom: String? = null,
    val module: String? = null
)

fun loadRooms(path: String): Map<String, String> =
    File(path).readLines().drop(1).filter { it.isNotBlank() }.associate {
        val parts = it.split(",")
        parts[0].trim() to parts[1].trim()
    }

// The lecture that is open for check-in right now (15 minutes before it starts until it ends)
fun openLecture(lectures: List<Lecture>, now: LocalDateTime): Lecture? {
    val time = now.toLocalTime()
    return lectures.firstOrNull {
        it.date == now.toLocalDate() &&
            !time.isBefore(it.start.minusMinutes(15)) &&
            time.isBefore(it.end)
    }
}

fun checkRoom(
    code: String,
    rooms: Map<String, String>,
    lectures: List<Lecture>,
    now: LocalDateTime,
    checkInsPath: String
): CheckResult {
    val scanned = rooms[code.trim()]
        ?: return CheckResult(CheckStatus.INVALID_QR, "This QR code is not recognised.")

    val lecture = openLecture(lectures, now) ?: return CheckResult(
        CheckStatus.NO_LECTURE,
        "You have no lecture right now.",
        scannedRoom = scanned
    )

    return if (lecture.location.equals(scanned, ignoreCase = true)) {
        val alreadyIn = (lecture.module to lecture.date.toString()) in loadCheckIns(checkInsPath)
        if (!alreadyIn) saveCheckIn(checkInsPath, checkInRow(lecture, now))
        CheckResult(
            CheckStatus.CORRECT,
            "You are in the right room. Attendance recorded.",
            scanned, lecture.location, lecture.module
        )
    } else {
        CheckResult(
            CheckStatus.WRONG_ROOM,
            "Wrong room! ${lecture.module} is in ${lecture.location}, but you scanned $scanned.",
            scanned, lecture.location, lecture.module
        )
    }
}