package com.example

import com.example.db.DatabaseFactory
import com.example.routes.registerRoutes
import io.ktor.server.netty.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import kotlinx.serialization.json.Json

// ESTA ES LA FORMA CORRECTA PARA QUE application.conf SE CARGUE
fun main(args: Array<String>): Unit =
    EngineMain.main(args)

@Suppress("unused") // Usado por application.conf
fun Application.module() {

    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            encodeDefaults = true
        })
    }

    // LEE CONFIGURACIÓN DESDE application.conf
    val dbUrl = environment.config.property("database.url").getString()
    val dbUser = environment.config.property("database.user").getString()
    val dbPass = environment.config.property("database.password").getString()
    val dbDriver = environment.config.property("database.driver").getString()

    DatabaseFactory.init(dbUrl, dbUser, dbPass, dbDriver)

    // Registra rutas
    registerRoutes()
}
