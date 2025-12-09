package com.pix6dwsx

import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureSerialization()   // JSON
    configureStatusPages()     // аккуратные ошибки
    configureRouting()         // маршруты (CRUD)
}