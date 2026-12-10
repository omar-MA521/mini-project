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

// A lecture is open for check-in from 15 minutes before it starts until it ends
private fun isOpen(lecture: Lecture, now: LocalDateTime): Boolean {
    val time = now.toLocalTime()
    return lecture.date == now.toLocalDate() &&
        !time.isBefore(lecture.start.minusMinutes(15)) &&
        time.isBefore(lecture.end)
}

fun openLecture(lectures: List<Lecture>, now: LocalDateTime): Lecture? =
    lectures.firstOrNull { isOpen(it, now) }

// The lecture a scan belongs to: the one on now, otherwise the next one coming up
fun lectureToCheck(lectures: List<Lecture>, now: LocalDateTime, module: String? = null): Lecture? {
    val candidates = lectures.filter { module == null || it.module.equals(module, true) }
    return candidates.firstOrNull { isOpen(it, now) }
        ?: candidates
            .filter { LocalDateTime.of(it.date, it.start).isAfter(now) }
            .minByOrNull { LocalDateTime.of(it.date, it.start) }
}

// Reads a room out of a scanned code: a room code (RM-CHEM), a room name, or a link holding either
fun resolveRoom(scanned: String, rooms: Map<String, String>): String? {
    val value = scanned.trim()
    val key = value.substringAfterLast("/").substringBefore("?").substringBefore("&").trim()
    return rooms.entries.firstOrNull { (code, name) ->
        code.equals(value, true) || name.equals(value, true) ||
            code.equals(key, true) || name.equals(key, true)
    }?.value
}

private val MODULE_IN_CODE = Regex("COMP\\d{4}", RegexOption.IGNORE_CASE)

fun checkRoom(
    code: String,
    rooms: Map<String, String>,
    lectures: List<Lecture>,
    now: LocalDateTime,
    checkInsPath: String
): CheckResult {
    val scannedText = code.trim()
    val module = MODULE_IN_CODE.find(scannedText)?.value?.uppercase()
    val scannedRoom = resolveRoom(scannedText, rooms)

    if (module == null && scannedRoom == null) {
        return CheckResult(CheckStatus.INVALID_QR, "This QR code is not recognised.")
    }

    val lecture = lectureToCheck(lectures, now, module)
        ?: return CheckResult(
            CheckStatus.NO_LECTURE,
            "There is no lecture to check in for yet.",
            scannedRoom = scannedRoom
        )

    // a QR code that names the module already identifies the session
    if (module != null) {
        val alreadyIn = (lecture.module to lecture.date.toString()) in loadCheckIns(checkInsPath)
        if (!alreadyIn) saveCheckIn(checkInsPath, checkInRow(lecture, now))
        return CheckResult(
            CheckStatus.CORRECT,
            "Checked in for ${lecture.module} at ${lecture.location}.",
            lecture.location, lecture.location, lecture.module
        )
    }

    return if (lecture.location.equals(scannedRoom, ignoreCase = true)) {
        val alreadyIn = (lecture.module to lecture.date.toString()) in loadCheckIns(checkInsPath)
        if (!alreadyIn) saveCheckIn(checkInsPath, checkInRow(lecture, now))
        CheckResult(
            CheckStatus.CORRECT,
            "You are in the right room. Attendance recorded.",
            scannedRoom, lecture.location, lecture.module
        )
    } else {
        CheckResult(
            CheckStatus.WRONG_ROOM,
            "Wrong room! ${lecture.module} is in ${lecture.location}, but you scanned $scannedRoom.",
            scannedRoom, lecture.location, lecture.module
        )
    }
}