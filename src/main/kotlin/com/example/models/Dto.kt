package com.example.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.time.Instant
import java.util.UUID

// ============================================
// SERIALIZADORES PERSONALIZADOS
// ============================================

object UUIDSerializer : KSerializer<UUID> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("UUID", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: UUID) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): UUID {
        return UUID.fromString(decoder.decodeString())
    }
}

object InstantSerializer : KSerializer<Instant> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("Instant", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Instant) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): Instant {
        return Instant.parse(decoder.decodeString())
    }
}

// ============================================
// REQUEST DTOs
// ============================================

@Serializable
data class ArtistCreateRequest(
    val name: String,
    val genre: String? = null
)

@Serializable
data class AlbumCreateRequest(
    val title: String,
    val releaseYear: Int? = null,
    @Serializable(with = UUIDSerializer::class)
    val artistId: UUID
)

@Serializable
data class TrackCreateRequest(
    val title: String,
    val duration: Int,
    @Serializable(with = UUIDSerializer::class)
    val albumId: UUID
)

// ============================================
// RESPONSE DTOs
// ============================================

@Serializable
data class ArtistResponse(
    @Serializable(with = UUIDSerializer::class)
    val id: UUID,
    val name: String,
    val genre: String? = null,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant,
    @Serializable(with = InstantSerializer::class)
    val updatedAt: Instant,
    val albums: List<AlbumResponse>? = null
)

@Serializable
data class AlbumResponse(
    @Serializable(with = UUIDSerializer::class)
    val id: UUID,
    val title: String,
    val releaseYear: Int? = null,
    @Serializable(with = UUIDSerializer::class)
    val artistId: UUID,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant,
    @Serializable(with = InstantSerializer::class)
    val updatedAt: Instant,
    val tracks: List<TrackResponse>? = null
)

@Serializable
data class TrackResponse(
    @Serializable(with = UUIDSerializer::class)
    val id: UUID,
    val title: String,
    val duration: Int,
    @Serializable(with = UUIDSerializer::class)
    val albumId: UUID,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant,
    @Serializable(with = InstantSerializer::class)
    val updatedAt: Instant
)

// ============================================
// WRAPPER PARA LISTAS
// ============================================

@Serializable
data class AlbumsListResponse(
    val data: List<AlbumResponse>
)

@Serializable
data class TracksListResponse(
    val data: List<TrackResponse>
)

@Serializable
data class ArtistsListResponse(
    val data: List<ArtistResponse>
)