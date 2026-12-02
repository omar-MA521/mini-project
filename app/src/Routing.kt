package org.jetbrains.amper.ktor

import java.time.LocalDateTime
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello welcome to UOL website")
        }

        get("/debug-lectures") {
            call.respondText(loadLectures("data/timetablesample.csv").toString())
        }

        get("/debug-next") {
            val lectures = loadLectures("data/timetablesample.csv")
            call.respondText(nextLecture(lectures, LocalDateTime.now()).toString())
        }

    }
}


