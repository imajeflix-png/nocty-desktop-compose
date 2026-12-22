package core.data

import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URLEncoder

data class ResolvedYouTubeAudio(val url: String, val mimeType: String)

private data class InnerTubeProfile(
    val name: String,
    val clientName: String,
    val clientId: String,
    val clientVersion: String,
    val userAgent: String,
    val endpoint: String,
    val music: Boolean = false
)

class YouTubeAudioResolver {
    private val client = HttpClientProvider.create()
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val profiles = listOf(
        InnerTubeProfile(
            "ANDROID_MUSIC", "ANDROID_MUSIC", "21", "7.29.52",
            "com.google.android.apps.youtube.music/7.29.52 (Linux; U; Android 14) gzip",
            "https://music.youtube.com/youtubei/v1/player?prettyPrint=false", true
        ),
        InnerTubeProfile(
            "IOS_MUSIC", "IOS_MUSIC", "26", "7.29.51",
            "com.google.ios.youtubemusic/7.29.51 (iPhone16,2; U; CPU iOS 17_5 like Mac OS X)",
            "https://music.youtube.com/youtubei/v1/player?prettyPrint=false", true
        ),
        InnerTubeProfile(
            "ANDROID_VR", "ANDROID_VR", "28", "1.60.19",
            "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; Quest 3 Build/SQ3A.220605.009.A1)",
            "https://www.youtube.com/youtubei/v1/player?prettyPrint=false"
        )
    )

    private val pipedMirrors = listOf(
        "https://pipedapi.kavin.rocks",
        "https://pipedapi.adminforge.de",
        "https://api.piped.private.coffee"
    )
    private val invidiousMirrors = listOf(
        "https://inv.nadeko.net",
        "https://invidious.nerdvpn.de",
        "https://yewtu.be"
    )

    suspend fun resolve(track: Track): ResolvedYouTubeAudio {
        val videoId = track.videoId.ifBlank { lockVideoId(track) }
            ?: throw IllegalStateException("YouTube Music could not find a matching full-length track")

        for (profile in profiles) {
            resolveInnerTube(profile, videoId)?.let { return it }
        }
        for (mirror in pipedMirrors) {
            resolvePiped(mirror, videoId)?.let { return it }
        }
        for (mirror in invidiousMirrors) {
            resolveInvidious(mirror, videoId)?.let { return it }
        }
        throw IllegalStateException("No compatible AAC/M4A full-song stream was available")
    }

    private suspend fun lockVideoId(track: Track): String? {
        val query = "${track.title} ${track.artist}"
        for (mirror in pipedMirrors) {
            runCatching {
                val encoded = URLEncoder.encode(query, Charsets.UTF_8)
                val body = client.get("$mirror/search?q=$encoded&filter=music_songs").bodyAsText()
                val items = json.parseToJsonElement(body).jsonObject["items"]?.jsonArray ?: return@runCatching null
                items.firstNotNullOfOrNull { item ->
                    val obj = item as? JsonObject
                    val url = obj?.get("url")?.jsonPrimitive?.contentOrNull.orEmpty()
                    url.substringAfter("v=", "").substringBefore("&").takeIf { it.length == 11 }
                }
            }.getOrNull()?.let { return it }
        }
        return null
    }

    private suspend fun resolveInnerTube(profile: InnerTubeProfile, videoId: String): ResolvedYouTubeAudio? {
        val body = """
            {
              "context":{"client":{
                "clientName":"${profile.clientName}",
                "clientVersion":"${profile.clientVersion}",
                "hl":"id","gl":"ID"
              }},
              "videoId":"$videoId",
              "contentCheckOk":true,
              "racyCheckOk":true
            }
        """.trimIndent()
        val text = runCatching {
            client.post(profile.endpoint) {
                header("User-Agent", profile.userAgent)
                header("X-YouTube-Client-Name", profile.clientId)
                header("X-YouTube-Client-Version", profile.clientVersion)
                if (profile.music) {
                    header("Origin", "https://music.youtube.com")
                    header("Referer", "https://music.youtube.com/")
                }
                contentType(ContentType.Application.Json)
                setBody(body)
            }.bodyAsText()
        }.getOrNull() ?: return null
        val root = runCatching { json.parseToJsonElement(text).jsonObject }.getOrNull() ?: return null
        val streaming = root["streamingData"]?.jsonObject ?: return null
        val formats = buildList {
            streaming["adaptiveFormats"]?.jsonArray?.let(::addAll)
            streaming["formats"]?.jsonArray?.let(::addAll)
        }
        return formats.firstNotNullOfOrNull { element ->
            val format = element as? JsonObject ?: return@firstNotNullOfOrNull null
            val mime = format["mimeType"]?.jsonPrimitive?.contentOrNull.orEmpty()
            if (format["signatureCipher"] != null || format["cipher"] != null) return@firstNotNullOfOrNull null
            val url = format["url"]?.jsonPrimitive?.contentOrNull.orEmpty()
            if (!url.startsWith("http") || !isJavaFxAacMime(mime)) null
            else ResolvedYouTubeAudio(url, mime.substringBefore(';'))
        }
    }

    private suspend fun resolvePiped(mirror: String, videoId: String): ResolvedYouTubeAudio? {
        val text = runCatching { client.get("$mirror/streams/$videoId").bodyAsText() }.getOrNull() ?: return null
        val root = runCatching { json.parseToJsonElement(text).jsonObject }.getOrNull() ?: return null
        val streams = root["audioStreams"]?.jsonArray ?: return null
        return streams.firstNotNullOfOrNull { element ->
            val stream = element as? JsonObject ?: return@firstNotNullOfOrNull null
            if (stream["videoOnly"]?.jsonPrimitive?.contentOrNull == "true") return@firstNotNullOfOrNull null
            val mime = stream["mimeType"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val url = stream["url"]?.jsonPrimitive?.contentOrNull.orEmpty()
            if (!url.startsWith("http") || !isJavaFxAacMime(mime)) null
            else ResolvedYouTubeAudio(url, mime.substringBefore(';'))
        }
    }

    private suspend fun resolveInvidious(mirror: String, videoId: String): ResolvedYouTubeAudio? {
        val text = runCatching { client.get("$mirror/api/v1/videos/$videoId").bodyAsText() }.getOrNull() ?: return null
        val root = runCatching { json.parseToJsonElement(text).jsonObject }.getOrNull() ?: return null
        val formats = root["adaptiveFormats"]?.jsonArray ?: return null
        return formats.firstNotNullOfOrNull { element ->
            val format = element as? JsonObject ?: return@firstNotNullOfOrNull null
            val mime = format["type"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val url = format["url"]?.jsonPrimitive?.contentOrNull.orEmpty()
            if (!url.startsWith("http") || !isJavaFxAacMime(mime)) null
            else ResolvedYouTubeAudio(url, mime.substringBefore(';'))
        }
    }

    private fun isJavaFxAacMime(mime: String): Boolean {
        val lower = mime.lowercase()
        return lower.startsWith("audio/") &&
            (lower.contains("mp4") || lower.contains("m4a") || lower.contains("aac")) &&
            !lower.contains("webm") && !lower.contains("opus")
    }
}
