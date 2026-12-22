package core.audio

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

enum class AudioStatus { IDLE, BUFFERING, READY, PLAYING, PAUSED, ERROR }

interface AudioEngine {
    val positionMs: StateFlow<Long>
    val durationMs: StateFlow<Long>
    val isPlaying: StateFlow<Boolean>
    val isBuffering: StateFlow<Boolean>
    val status: StateFlow<AudioStatus>
    val volume: StateFlow<Float>

    fun play(source: String?, durationMs: Long = 180_000L)
    fun pause()
    fun resume()
    fun seek(positionMs: Long)
    fun setVolume(value: Float)
    fun stop()
}

class DesktopFallbackAudioEngine(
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

    private var tickerJob: Job? = null
    private val lastTick = AtomicLong(System.nanoTime())

    override fun play(source: String?, durationMs: Long) {
        tickerJob?.cancel()
        _durationMs.value = durationMs.coerceAtLeast(1_000L)
        _positionMs.value = 0L
        _isBuffering.value = true
        _status.value = AudioStatus.BUFFERING
        scope.launch {
            delay(120)
            _isBuffering.value = false
            _status.value = AudioStatus.PLAYING
            _isPlaying.value = true
            startTicker()
        }
    }

    override fun pause() {
        _isPlaying.value = false
        _status.value = AudioStatus.PAUSED
        tickerJob?.cancel()
    }

    override fun resume() {
        if (_durationMs.value <= 0L) return
        _isPlaying.value = true
        _status.value = AudioStatus.PLAYING
        startTicker()
    }

    override fun seek(positionMs: Long) {
        _positionMs.value = positionMs.coerceIn(0L, _durationMs.value)
    }

    override fun setVolume(value: Float) {
        _volume.value = value.coerceIn(0f, 1f)
    }

    override fun stop() {
        tickerJob?.cancel()
        _isPlaying.value = false
        _positionMs.value = 0L
        _status.value = AudioStatus.IDLE
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            lastTick.set(System.nanoTime())
            while (isActive && _isPlaying.value) {
                val now = System.nanoTime()
                val elapsed = ((now - lastTick.getAndSet(now)) / 1_000_000L).coerceAtLeast(0L)
                val next = (_positionMs.value + elapsed).coerceAtMost(_durationMs.value)
                _positionMs.value = next
                if (next >= _durationMs.value) {
                    _isPlaying.value = false
                    _status.value = AudioStatus.READY
                    break
                }
                delay(250)
            }
        }
    }
}
