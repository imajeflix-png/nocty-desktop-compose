package core.data

import core.data.HttpClientProvider
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.net.URLEncoder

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
        val youtubeTracks = searchYouTubeMusic(query, limit)
        val iTunesTracks = json.decodeFromString<ITunesResponse>(body).results.mapNotNull { item ->
            val title = item.trackName?.trim().orEmpty()
            val artist = item.artistName?.trim().orEmpty()
            if (title.isEmpty() || artist.isEmpty()) null
            else {
                val youtube = youtubeTracks.minByOrNull {
                    titleDistance(normalize(title), normalize(it.title)) +
                        titleDistance(normalize(artist), normalize(it.artist))
                }
                Track(
                id = item.trackId?.toString() ?: "${artist}-${title}",
                title = title,
                artist = artist,
                album = item.collectionName.orEmpty(),
                durationSec = ((item.trackTimeMillis ?: 180_000L) / 1000L).toInt(),
                coverUrl = item.artworkUrl100?.replace("100x100bb", "1000x1000bb").orEmpty(),
                previewUrl = item.previewUrl.orEmpty(),
                sourceUrl = "",
                videoId = youtube?.videoId.orEmpty()
                )
            }
        }
        val iTunesKeys = iTunesTracks.map { normalize(it.title) to normalize(it.artist) }.toSet()
        return iTunesTracks + youtubeTracks.filterNot { (normalize(it.title) to normalize(it.artist)) in iTunesKeys }
    }

    private suspend fun searchYouTubeMusic(query: String, limit: Int): List<Track> {
        val mirrors = listOf(
            "https://pipedapi.kavin.rocks",
            "https://pipedapi.adminforge.de",
            "https://api.piped.private.coffee"
        )
        for (mirror in mirrors) {
            val text = runCatching {
                val encoded = URLEncoder.encode(query, Charsets.UTF_8)
                client.get("$mirror/search?q=$encoded&filter=music_songs").bodyAsText()
            }.getOrNull() ?: continue
            val root = runCatching { json.parseToJsonElement(text).jsonObject }.getOrNull() ?: continue
            val items = root["items"]?.jsonArray ?: continue
            val tracks = items.take(limit).mapNotNull { element ->
                val item = element as? JsonObject ?: return@mapNotNull null
                val url = item["url"]?.jsonPrimitive?.contentOrNull.orEmpty()
                val videoId = url.substringAfter("v=", "").substringBefore("&")
                if (videoId.length != 11) return@mapNotNull null
                val title = item["title"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                val artist = item["uploaderName"]?.jsonPrimitive?.contentOrNull
                    ?.replace(" - Topic", "")?.trim().orEmpty()
                if (title.isBlank() || artist.isBlank()) null
                else Track(
                    id = "ytm-$videoId",
                    title = title,
                    artist = artist,
                    durationSec = item["duration"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 0,
                    coverUrl = item["thumbnail"]?.jsonPrimitive?.contentOrNull?.replace("hqdefault", "maxresdefault").orEmpty(),
                    videoId = videoId
                )
            }
            if (tracks.isNotEmpty()) return tracks
        }
        return emptyList()
    }

    private fun normalize(value: String): String =
        value.lowercase().filter { it.isLetterOrDigit() || it.isWhitespace() }.split(Regex("\\s+")).joinToString(" ").trim()

    private fun titleDistance(a: String, b: String): Int =
        if (a.isEmpty() || b.isEmpty()) 20 else if (a.contains(b) || b.contains(a)) 0 else 10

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
