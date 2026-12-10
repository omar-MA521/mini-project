package org.jetbrains.amper.ktor

import io.ktor.server.application.*
import io.ktor.server.pebble.*
import io.pebbletemplates.pebble.loader.ClasspathLoader

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    install(Pebble) {
        loader(ClasspathLoader().apply { prefix = "templates" })
    }
    configureRouting()
}