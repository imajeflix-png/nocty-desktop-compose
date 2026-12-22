package core.data

import core.data.HttpClientProvider
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class ITunesResponse(val results: List<ITunesResult> = emptyList())

@Serializable
private data class ITunesResult(
    val trackId: Long? = null,
    val artistName: String? = null,
    val trackName: String? = null,
    val collectionName: String? = null,
    val artworkUrl100: String? = null,
    val trackTimeMillis: Long? = null,
    val previewUrl: String? = null
)

@Serializable
private data class LRCLibRecord(
    val syncedLyrics: String? = null,
    val plainLyrics: String? = null
)

class RealCatalogRepository {
    private val client = HttpClientProvider.create()
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    suspend fun search(query: String, limit: Int = 24): List<Track> {
        if (query.isBlank()) return emptyList()
        val body = client.get("https://itunes.apple.com/search") {
            parameter("term", query)
            parameter("entity", "song")
            parameter("country", "US")
            parameter("limit", limit)
        }.bodyAsText()
        return json.decodeFromString<ITunesResponse>(body).results.mapNotNull { item ->
            val title = item.trackName?.trim().orEmpty()
            val artist = item.artistName?.trim().orEmpty()
            if (title.isEmpty() || artist.isEmpty()) null
            else Track(
                id = item.trackId?.toString() ?: "${artist}-${title}",
                title = title,
                artist = artist,
                album = item.collectionName.orEmpty(),
                durationSec = ((item.trackTimeMillis ?: 180_000L) / 1000L).toInt(),
                coverUrl = item.artworkUrl100?.replace("100x100bb", "1000x1000bb").orEmpty(),
                previewUrl = item.previewUrl.orEmpty(),
                sourceUrl = item.previewUrl.orEmpty()
            )
        }
    }

    suspend fun fetchLyrics(track: Track): List<LyricLine> {
        val body = client.get("https://lrclib.net/api/get") {
            parameter("track_name", track.title)
            parameter("artist_name", track.artist)
            parameter("duration", track.durationSec)
        }.bodyAsText()
        val record = runCatching { json.decodeFromString<LRCLibRecord>(body) }.getOrNull() ?: return emptyList()
        val synced = record.syncedLyrics?.let(::parseLrc).orEmpty()
        if (synced.isNotEmpty()) return synced
        return record.plainLyrics?.lineSequence()?.mapIndexed { index, text ->
            LyricLine(index * 5.0, text.trim())
        }?.filter { it.text.isNotBlank() }?.toList().orEmpty()
    }
}
