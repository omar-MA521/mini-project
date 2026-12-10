package org.jetbrains.amper.ktor

import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.pebble.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.time.LocalDateTime
import java.time.ZoneId

private const val TIMETABLE = "data/timetablesample.csv"
private const val CHECKINS = "data/checkins.csv"
private const val ROOMS = "data/rooms.csv"
private const val MODULES = "data/modules.csv"

// optional ?now=2026-12-10T09:05:00 for testing
private fun ApplicationCall.currentTime(): LocalDateTime =
    request.queryParameters["now"]?.let { LocalDateTime.parse(it) }
        ?: LocalDateTime.now(ZoneId.of("Europe/London"))

private suspend fun ApplicationCall.respondCheckIn(code: String?) {
    val result = if (code.isNullOrBlank()) null else toView(
        checkRoom(code, loadRooms(ROOMS), loadLectures(TIMETABLE), currentTime(), CHECKINS)
    )
    val model = buildMap<String, Any> {
        put("active", "checkin")
        put("history", checkInHistory(CHECKINS))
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

        // Page + QR links: /checkin?code=RM-CHEM
        get("/checkin") { call.respondCheckIn(call.request.queryParameters["code"]) }

        // The form on checkin.peb
        post("/checkin") { call.respondCheckIn(call.receiveParameters()["room"]) }

        get("/debug-lectures") {
            call.respondText(loadLectures(TIMETABLE).toString())
        }

        get("/debug-next") {
            call.respondText(nextLecture(loadLectures(TIMETABLE), LocalDateTime.now()).toString())
        }
    }
}