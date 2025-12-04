package com.example.models

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp

object Artistas : Table("artistas") {
    val id = uuid("id").autoGenerate()
    override val primaryKey = PrimaryKey(id)

    val name = varchar("name", 100)
    val genre = varchar("genre", 50).nullable()
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}

object Albumes : Table("albumes") {
    val id = uuid("id").autoGenerate()
    override val primaryKey = PrimaryKey(id)

    val title = varchar("title", 150)
    val releaseYear = integer("release_year").nullable()
    val artistId = uuid("artist_id").references(
        Artistas.id,
        onDelete = org.jetbrains.exposed.sql.ReferenceOption.RESTRICT,
        onUpdate = org.jetbrains.exposed.sql.ReferenceOption.CASCADE
    )
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}

object Tracks : Table("tracks") {
    val id = uuid("id").autoGenerate()
    override val primaryKey = PrimaryKey(id)

    val title = varchar("title", 150)
    val duration = integer("duration")
    val albumId = uuid("album_id").references(
        Albumes.id,
        onDelete = org.jetbrains.exposed.sql.ReferenceOption.RESTRICT,
        onUpdate = org.jetbrains.exposed.sql.ReferenceOption.CASCADE
    )
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}