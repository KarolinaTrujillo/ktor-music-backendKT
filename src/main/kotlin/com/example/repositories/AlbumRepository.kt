package com.example.repositories

import com.example.models.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID
import java.time.Instant
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq

class AlbumRepository {

    fun create(req: AlbumCreateRequest): AlbumResponse = transaction {
        // Validate that the artist exists
        val artistExists = Artistas
            .select { Artistas.id eq req.artistId }
            .limit(1)
            .any()

        if (!artistExists) throw NoSuchElementException("Artist not found")

        val newId = UUID.randomUUID()
        val now = Instant.now()

        Albumes.insert { row ->
            row[Albumes.id] = newId
            row[Albumes.title] = req.title
            row[Albumes.releaseYear] = req.releaseYear
            row[Albumes.artistId] = req.artistId
            row[Albumes.createdAt] = now
            row[Albumes.updatedAt] = now
        }

        AlbumResponse(
            id = newId,
            title = req.title,
            releaseYear = req.releaseYear,
            artistId = req.artistId,
            createdAt = now,
            updatedAt = now,
            tracks = null
        )
    }

    fun list(artistId: UUID?, year: Int?): List<AlbumResponse> = transaction {
        val baseQuery = Albumes.selectAll()

        val filteredQuery = when {
            artistId != null && year != null ->
                Albumes.select { (Albumes.artistId eq artistId) and (Albumes.releaseYear eq year) }
            artistId != null ->
                Albumes.select { Albumes.artistId eq artistId }
            year != null ->
                Albumes.select { Albumes.releaseYear eq year }
            else ->
                baseQuery
        }

        filteredQuery.map { row ->
            AlbumResponse(
                id = row[Albumes.id],
                title = row[Albumes.title],
                releaseYear = row[Albumes.releaseYear],
                artistId = row[Albumes.artistId],
                createdAt = row[Albumes.createdAt],
                updatedAt = row[Albumes.updatedAt],
                tracks = null
            )
        }
    }

    fun findById(id: UUID, includeTracks: Boolean): AlbumResponse? = transaction {
        val row = Albumes
            .select { Albumes.id eq id }
            .singleOrNull() ?: return@transaction null

        val tracks = if (includeTracks) {
            Tracks
                .select { Tracks.albumId eq id }
                .map { trackRow ->
                    TrackResponse(
                        id = trackRow[Tracks.id],
                        title = trackRow[Tracks.title],
                        duration = trackRow[Tracks.duration],
                        albumId = trackRow[Tracks.albumId],
                        createdAt = trackRow[Tracks.createdAt],
                        updatedAt = trackRow[Tracks.updatedAt]
                    )
                }
        } else null

        AlbumResponse(
            id = row[Albumes.id],
            title = row[Albumes.title],
            releaseYear = row[Albumes.releaseYear],
            artistId = row[Albumes.artistId],
            createdAt = row[Albumes.createdAt],
            updatedAt = row[Albumes.updatedAt],
            tracks = tracks
        )
    }

    fun update(id: UUID, req: AlbumCreateRequest): AlbumResponse? = transaction {
        val exists = Albumes
            .select { Albumes.id eq id }
            .count() > 0

        if (!exists) return@transaction null

        // Verify artist exists
        val artistExists = Artistas
            .select { Artistas.id eq req.artistId }
            .limit(1)
            .any()

        if (!artistExists) throw NoSuchElementException("Artist not found")

        val now = Instant.now()
        Albumes.update({ Albumes.id eq id }) { row ->
            row[Albumes.title] = req.title
            row[Albumes.releaseYear] = req.releaseYear
            row[Albumes.artistId] = req.artistId
            row[Albumes.updatedAt] = now
        }

        findById(id, includeTracks = false)
    }

    fun delete(id: UUID): Boolean = transaction {
        val hasTracks = Tracks
            .select { Tracks.albumId eq id }
            .limit(1)
            .any()

        if (hasTracks) return@transaction false

        Albumes.deleteWhere { Albumes.id eq id } > 0
    }
}