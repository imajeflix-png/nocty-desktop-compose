package core.state

import core.audio.JavaFxAudioEngine
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import core.data.NoctySettings
import core.data.Track
import core.data.LyricLine
import core.data.RealCatalogRepository
import core.data.YouTubeAudioResolver

class AppState {
    var settings by mutableStateOf(NoctySettings())
    var activeTrack by mutableStateOf<Track?>(null)
    var isPlaying by mutableStateOf(false)
    var positionMs by mutableStateOf(0L)
    var durationMs by mutableStateOf(0L)
    var isBuffering by mutableStateOf(false)
    var isResolvingStream by mutableStateOf(false)
    var playbackError by mutableStateOf<String?>(null)
    var lyrics by mutableStateOf(listOf<LyricLine>())
    var activeLyricIndex by mutableStateOf(-1)

    var queue by mutableStateOf(listOf<Track>())
        private set
    var repeatMode by mutableStateOf(RepeatMode.OFF)
        private set
    var shuffleEnabled by mutableStateOf(false)
        private set

    val audioEngine = JavaFxAudioEngine(CoroutineScope(Dispatchers.Default))
    val catalogRepository = RealCatalogRepository()
    private val youtubeAudioResolver = YouTubeAudioResolver()
    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        scope.launch { audioEngine.positionMs.collectLatest { positionMs = it } }
        scope.launch { audioEngine.durationMs.collectLatest { durationMs = it } }
        scope.launch { audioEngine.isPlaying.collectLatest { isPlaying = it } }
        scope.launch { audioEngine.isBuffering.collectLatest { isBuffering = it } }
        scope.launch { audioEngine.errorMessage.collectLatest { playbackError = it } }
        scope.launch {
            while (true) {
                kotlinx.coroutines.delay(80)
                activeLyricIndex = core.data.activeLyricIndex(lyrics, positionMs)
            }
        }
    }

    fun updateSettings(update: (NoctySettings) -> NoctySettings) {
        settings = update(settings)
    }

    fun replaceQueue(tracks: List<Track>) {
        queue = dedupe(tracks)
    }

    fun addToQueue(track: Track) {
        if (queue.none { it.id == track.id }) queue = queue + track
    }

    fun removeFromQueue(trackId: String) {
        queue = queue.filterNot { it.id == trackId }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        if (fromIndex !in queue.indices || toIndex !in queue.indices || fromIndex == toIndex) return
        queue = queue.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
    }

    fun setShuffle(enabled: Boolean) {
        shuffleEnabled = enabled
        if (enabled) queue = dedupe(queue).shuffled()
    }

    fun cycleRepeatMode() {
        repeatMode = when (repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
    }

    fun playTrack(track: Track) {
        activeTrack = track
        playbackError = null
        scope.launch {
            isResolvingStream = true
            val resolved = runCatching { youtubeAudioResolver.resolve(track) }.getOrElse { error ->
                playbackError = error.message ?: "Unable to resolve full-song audio"
                isResolvingStream = false
                null
            }
            if (resolved != null) {
                val duration = (track.durationSec.takeIf { it > 0 } ?: 180) * 1000L
                audioEngine.play(resolved.url, duration)
                isResolvingStream = false
            }
        }
    }

    fun togglePlay() {
        if (audioEngine.isPlaying.value) audioEngine.pause() else audioEngine.resume()
    }

    fun next() {
        if (queue.isEmpty()) return
        val currentIndex = queue.indexOfFirst { it.id == activeTrack?.id }
        val nextIndex = if (repeatMode == RepeatMode.ONE) currentIndex else (currentIndex + 1).coerceAtMost(queue.lastIndex)
        val next = queue.getOrNull(if (nextIndex >= 0) nextIndex else 0) ?: return
        playTrack(next)
    }

    fun previous() {
        if (positionMs > 4_000) {
            seek(0)
            return
        }
        if (queue.isEmpty()) return
        val currentIndex = queue.indexOfFirst { it.id == activeTrack?.id }.coerceAtLeast(0)
        playTrack(queue[(currentIndex - 1).coerceAtLeast(0)])
    }

    fun seek(ms: Long) = audioEngine.seek(ms)

    fun setVolume(value: Float) = audioEngine.setVolume(value)

    private fun dedupe(tracks: List<Track>): List<Track> {
        val seen = mutableSetOf<String>()
        return tracks.filter { seen.add(it.id) }
    }

    enum class RepeatMode { OFF, ALL, ONE }
}
