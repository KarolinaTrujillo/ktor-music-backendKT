package com.example.repositories

import com.example.models.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant
import java.util.UUID

class ArtistRepository {

    fun create(req: ArtistCreateRequest): ArtistResponse = transaction {
        val newId = UUID.randomUUID()
        val now = Instant.now()

        Artistas.insert { row ->
            row[Artistas.id] = newId
            row[Artistas.name] = req.name
            row[Artistas.genre] = req.genre
            row[Artistas.createdAt] = now
            row[Artistas.updatedAt] = now
        }

        ArtistResponse(
            id = newId,
            name = req.name,
            genre = req.genre,
            createdAt = now,
            updatedAt = now,
            albums = null
        )
    }

    fun list(limit: Int?, offset: Long?): List<ArtistResponse> = transaction {
        Artistas.selectAll()
            .limit(limit ?: 100, offset ?: 0L)
            .map { row ->
                ArtistResponse(
                    id = row[Artistas.id],
                    name = row[Artistas.name],
                    genre = row[Artistas.genre],
                    createdAt = row[Artistas.createdAt],
                    updatedAt = row[Artistas.updatedAt],
                    albums = null
                )
            }
    }

    fun findById(id: UUID, includeAlbums: Boolean = true): ArtistResponse? = transaction {
        val row = Artistas.select { Artistas.id eq id }.singleOrNull() ?: return@transaction null

        val albums = if (includeAlbums) {
            Albumes.select { Albumes.artistId eq id }
                .map { albumRow ->
                    val albumId = albumRow[Albumes.id]
                    val tracks = Tracks.select { Tracks.albumId eq albumId }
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

                    AlbumResponse(
                        id = albumId,
                        title = albumRow[Albumes.title],
                        releaseYear = albumRow[Albumes.releaseYear],
                        artistId = albumRow[Albumes.artistId],
                        createdAt = albumRow[Albumes.createdAt],
                        updatedAt = albumRow[Albumes.updatedAt],
                        tracks = tracks
                    )
                }
        } else null

        ArtistResponse(
            id = row[Artistas.id],
            name = row[Artistas.name],
            genre = row[Artistas.genre],
            createdAt = row[Artistas.createdAt],
            updatedAt = row[Artistas.updatedAt],
            albums = albums
        )
    }

    fun update(id: UUID, update: ArtistCreateRequest): ArtistResponse? = transaction {
        val exists = Artistas.select { Artistas.id eq id }.count() > 0
        if (!exists) return@transaction null

        val now = Instant.now()
        Artistas.update({ Artistas.id eq id }) { row ->
            row[Artistas.name] = update.name
            row[Artistas.genre] = update.genre
            row[Artistas.updatedAt] = now
        }

        findById(id, includeAlbums = false)
    }

    fun delete(id: UUID): Boolean = transaction {
        val hasAlbums = Albumes.select { Albumes.artistId eq id }.limit(1).any()
        if (hasAlbums) return@transaction false

        Artistas.deleteWhere { Artistas.id eq id } > 0
    }
}