package com.example.db

import com.example.models.Albumes
import com.example.models.Artistas
import com.example.models.Tracks
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {

    fun init(url: String, user: String, password: String, driver: String) {
        val config = HikariConfig().apply {
            jdbcUrl = url
            username = user
            this.password = password
            driverClassName = driver
            maximumPoolSize = 10
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
        }

        val dataSource = HikariDataSource(config)
        Database.connect(dataSource)

        // Verificar conexión y crear tablas si no existen
        transaction {
            // Las tablas ya existen en PostgreSQL, pero esto asegura compatibilidad
            // SchemaUtils.create(Artistas, Albumes, Tracks)
        }
    }
}