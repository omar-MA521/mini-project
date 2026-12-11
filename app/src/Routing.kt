package org.jetbrains.amper.ktor

import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.pebble.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val TIMETABLE = "data/timetablesample.csv"
private const val CHECKINS = "data/checkins.csv"
private const val ROOMS = "data/rooms.csv"
private const val MODULES = "data/modules.csv"

private const val STUDENT_NAME = "Youssef Abouyoussef"
private const val STUDENT_EMAIL = "vfhz0476@leeds.ac.uk"

private val HOURS = (0..23).map { it.toString().padStart(2, '0') }
private val MINUTES = (0..11).map { (it * 5).toString().padStart(2, '0') }
private val SESSION_DATE_FORMAT = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)

// optional ?now=2026-12-10T09:05:00 for testing
private fun ApplicationCall.currentTime(): LocalDateTime =
    request.queryParameters["now"]?.let { LocalDateTime.parse(it) }
        ?: LocalDateTime.now(ZoneId.of("Europe/London"))

private fun ApplicationCall.webCheckInModel(message: String? = null, ok: Boolean = false): Map<String, Any> {
    val lectures = checkableLectures(loadLectures(TIMETABLE), currentTime())
    val session = lectures.firstOrNull()
    return buildMap<String, Any> {
        put("active", "webcheckin")
        put("hasLectures", lectures.isNotEmpty())
        put("reasons", WEB_CHECK_IN_REASONS)
        put("studentName", STUDENT_NAME)
        put("studentEmail", STUDENT_EMAIL)
        put("hours", HOURS)
        put("minutes", MINUTES)
        put("locations", loadRooms(ROOMS).values.sorted())
        if (session != null) {
            put("sessionKey", "${session.module}|${session.date}|${session.start}")
            put("sessionDate", session.date.format(SESSION_DATE_FORMAT))
            put("sessionModule", session.module)
            put("sessionTitle", loadModuleTitles(MODULES)[session.module] ?: "")
            put("sessionLocation", session.location)
            put("sessionHour", session.start.toString().substringBefore(":"))
            put("sessionMinute", session.start.toString().substringAfter(":"))
        }
        if (message != null) {
            put("message", message)
            put("ok", ok)
        }
    }
}

private suspend fun ApplicationCall.respondCheckIn(code: String?) {
    val result = if (code.isNullOrBlank()) null else toView(
        checkRoom(code, loadRooms(ROOMS), loadLectures(TIMETABLE), currentTime(), CHECKINS)
    )
    val open = lectureToCheck(loadLectures(TIMETABLE), currentTime())
    val model = buildMap<String, Any> {
        put("active", "checkin")
        put("history", checkInHistory(CHECKINS))
        put("hasOpen", open != null)
        put(
            "openText",
            open?.let { "Check in for ${it.module} at ${it.location}." }
                ?: "No lecture is open for check-in right now."
        )
        if (result != null) put("result", result)
    }
    respond(PebbleContent("checkin.peb", model))
}

fun Application.configureRouting() {
    routing {
        staticResources("/static", "static")

        get("/") {
            val lectures = loadLectures(TIMETABLE)
            val next = nextLectureView(lectures, loadModuleTitles(MODULES), call.currentTime())
            val model = buildMap<String, Any> {
                put("active", "home")
                if (next != null) put("nextLecture", next)
            }
            call.respond(PebbleContent("home.peb", model))
        }

        get("/attendance") {
            val (modules, sessions) = attendanceViews(
                loadLectures(TIMETABLE), loadCheckIns(CHECKINS),
                loadModuleTitles(MODULES), call.currentTime()
            )
            val model = mapOf<String, Any>(
                "active" to "attendance",
                "modules" to modules,
                "sessions" to sessions
            )
            call.respond(PebbleContent("attendance.peb", model))
        }

        get("/web-check-in") {
            call.respond(PebbleContent("webcheckin.peb", call.webCheckInModel()))
        }

        post("/web-check-in") {
            val params = call.receiveParameters()
            val lecture = webCheckInLecture(loadLectures(TIMETABLE), params["lecture"], call.currentTime())
            val reason = params["reason"].orEmpty()
            val details = params["details"].orEmpty()
            val location = params["location"].orEmpty()
            val hour = params["hour"].orEmpty()
            val minute = params["minute"].orEmpty()
            val chosen = if (lecture != null && hour.isNotBlank() && minute.isNotBlank()) {
                runCatching {
                    lecture.copy(
                        start = LocalTime.parse("$hour:$minute"),
                        location = location.ifBlank { lecture.location }
                    )
                }.getOrNull()
            } else null
            val (message, ok) = when {
                chosen == null -> "Choose one of today's lectures." to false
                reason.isBlank() -> "Choose a reason for your web check-in." to false
                saveWebCheckIn(CHECKINS, chosen, reason, details, call.currentTime()) ->
                    "Checked in for ${chosen.module} - ${chosen.location}." to true
                else -> "You are already checked in for ${chosen.module}." to false
            }
            call.respond(PebbleContent("webcheckin.peb", call.webCheckInModel(message, ok)))
        }

        // Page + QR links: /checkin?code=RM-CHEM
        get("/checkin") { call.respondCheckIn(call.request.queryParameters["code"]) }

        // Posted by the camera scanner once a QR code is read
        post("/checkin") {
            val params = call.receiveParameters()
            call.respondCheckIn(params["code"] ?: params["room"])
        }

        get("/debug-lectures") {
            call.respondText(loadLectures(TIMETABLE).toString())
        }

        get("/debug-next") {
            call.respondText(nextLecture(loadLectures(TIMETABLE), LocalDateTime.now()).toString())
        }
    }
}
