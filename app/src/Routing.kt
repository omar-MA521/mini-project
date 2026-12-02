package org.jetbrains.amper.ktor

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
    }
}


