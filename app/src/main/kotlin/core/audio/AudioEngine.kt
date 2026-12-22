package core.audio

import javafx.application.Platform
import javafx.scene.media.Media
import javafx.scene.media.MediaPlayer
import javafx.util.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

private val javaFxInitialized = AtomicBoolean(false)

private fun initializeJavaFx(): Boolean {
    if (javaFxInitialized.get()) return true
    return try {
        Platform.startup {}
        Platform.setImplicitExit(false)
        javaFxInitialized.set(true)
        true
    } catch (_: IllegalStateException) {
        runCatching { Platform.setImplicitExit(false) }
        javaFxInitialized.set(true)
        true
    } catch (_: Throwable) {
        false
    }
}

enum class AudioStatus { IDLE, BUFFERING, READY, PLAYING, PAUSED, ERROR }

interface AudioEngine {
    val positionMs: StateFlow<Long>
    val durationMs: StateFlow<Long>
    val isPlaying: StateFlow<Boolean>
    val isBuffering: StateFlow<Boolean>
    val status: StateFlow<AudioStatus>
    val volume: StateFlow<Float>
    val errorMessage: StateFlow<String?>

    fun play(source: String?, durationMs: Long = 180_000L)
    fun pause()
    fun resume()
    fun seek(positionMs: Long)
    fun setVolume(value: Float)
    fun stop()
}

class JavaFxAudioEngine(
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) : AudioEngine {
    private val _positionMs = MutableStateFlow(0L)
    override val positionMs: StateFlow<Long> = _positionMs.asStateFlow()
    private val _durationMs = MutableStateFlow(0L)
    override val durationMs: StateFlow<Long> = _durationMs.asStateFlow()
    private val _isPlaying = MutableStateFlow(false)
    override val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()
    private val _isBuffering = MutableStateFlow(false)
    override val isBuffering: StateFlow<Boolean> = _isBuffering.asStateFlow()
    private val _status = MutableStateFlow(AudioStatus.IDLE)
    override val status: StateFlow<AudioStatus> = _status.asStateFlow()
    private val _volume = MutableStateFlow(0.8f)
    override val volume: StateFlow<Float> = _volume.asStateFlow()
    private val _errorMessage = MutableStateFlow<String?>(null)
    override val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    @Volatile private var player: MediaPlayer? = null
    private var ticker: Job? = null

    override fun play(source: String?, durationMs: Long) {
        stop()
        _errorMessage.value = null
        if (source.isNullOrBlank()) {
            _errorMessage.value = "No playable audio stream was provided"
            _status.value = AudioStatus.ERROR
            return
        }
        if (!initializeJavaFx()) {
            _errorMessage.value = "JavaFX audio could not be initialized"
            _status.value = AudioStatus.ERROR
            return
        }
        _isBuffering.value = true
        _status.value = AudioStatus.BUFFERING
        runOnFxThread {
            try {
                val media = Media(source)
                val nextPlayer = MediaPlayer(media)
                player = nextPlayer
                nextPlayer.volume = _volume.value.toDouble()
                nextPlayer.setOnReady {
                    val mediaDuration = nextPlayer.media.duration.toMillis()
                    _durationMs.value = if (mediaDuration.isFinite() && mediaDuration > 0) mediaDuration.toLong() else durationMs
                    _isBuffering.value = false
                    _status.value = AudioStatus.READY
                    nextPlayer.play()
                }
                nextPlayer.setOnPlaying {
                    _isPlaying.value = true
                    _status.value = AudioStatus.PLAYING
                    startTicker()
                }
                nextPlayer.setOnPaused {
                    _isPlaying.value = false
                    _status.value = AudioStatus.PAUSED
                }
                nextPlayer.setOnError {
                    _isBuffering.value = false
                    _isPlaying.value = false
                    _errorMessage.value = nextPlayer.error?.message ?: "The audio stream failed or expired"
                    _status.value = AudioStatus.ERROR
                }
            } catch (error: Throwable) {
                _isBuffering.value = false
                _errorMessage.value = error.message ?: "Unable to open the audio stream"
                _status.value = AudioStatus.ERROR
            }
        }
    }

    override fun pause() {
        runOnFxThread { player?.pause() }
    }

    override fun resume() {
        runOnFxThread { player?.play() }
    }

    override fun seek(positionMs: Long) {
        _positionMs.value = positionMs.coerceAtLeast(0L)
        runOnFxThread { player?.seek(Duration.millis(positionMs.toDouble())) }
    }

    override fun setVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        _volume.value = clamped
        runOnFxThread { player?.volume = clamped.toDouble() }
    }

    override fun stop() {
        ticker?.cancel()
        runOnFxThread {
            player?.stop()
            player?.dispose()
            player = null
        }
        _isPlaying.value = false
        _positionMs.value = 0L
    }

    private fun runOnFxThread(block: () -> Unit) {
        if (!javaFxInitialized.get()) return
        if (runCatching { Platform.isFxApplicationThread() }.getOrDefault(false)) block()
        else runCatching { Platform.runLater(block) }.onFailure {
            _errorMessage.value = it.message ?: "JavaFX is unavailable"
            _status.value = AudioStatus.ERROR
        }
    }

    private fun startTicker() {
        ticker?.cancel()
        ticker = scope.launch {
            while (isActive && _isPlaying.value) {
                val current = player?.currentTime?.toMillis()
                if (current != null && current.isFinite()) _positionMs.value = current.toLong()
                delay(250)
            }
        }
    }
}
