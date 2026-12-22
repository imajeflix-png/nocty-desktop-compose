package core.data

import kotlinx.serialization.Serializable

@Serializable
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val coverUrl: String = "",
    val durationSec: Int = 0,
    val previewUrl: String = "",
    val sourceUrl: String = "",
    val videoId: String = ""
)

@Serializable
data class LyricLine(val time: Double, val text: String)

@Serializable
data class NoctySettings(
    val language: String = "id",
    val themeMode: String = "dark",
    val glassIntensity: Float = 1f,
    val audioQuality: String = "lossless",
    val transitionMode: String = "automix",
    val gaplessPlayback: Boolean = true,
    val crossfadeSeconds: Int = 3,
    val volumeNormalization: Boolean = true,
    val defaultPitchLock: Boolean = true,
    val floatingDynamicIslandEnabled: Boolean = false,
    val dynamicIslandModel: String = "capsule",
    val dynamicIslandMaterial: String = "oled_black",
    val dynamicIslandOffsetX: Int = 0,
    val dynamicIslandOffsetY: Int = 0,
    val dynamicIslandScale: Float = 1f,
    val showNowPlayingToFriends: Boolean = true,
    val defaultTwinRoomPublic: Boolean = true,
    val snitchModeEnabled: Boolean = true,
    val isSocialProfilePublic: Boolean = true,
    val aiRadioDjEnabled: Boolean = true,
    val aiRadioDjVoiceStyle: String = "cowok",
    val dataSaverEnabled: Boolean = false,
    val profileBackgroundMode: String = "track_cover",
    val profileBackgroundBlur: Float = 0.22f,
    val profileBackgroundDim: Float = 0.45f,
    val profileBackgroundMonochrome: Boolean = true,
    val backgroundKeepAlive: Boolean = true,
    val crittersAnimationEnabled: Boolean = true,
    val dynamicIslandNotifDuration: String = "3s",
    val dynamicIslandAccent: String = "neutral",
    val dynamicIslandCompactMode: String = "ringkas",
    val dynamicIslandShape: String = "mengambang",
    val dynamicIslandAnimationSpeed: String = "normal",
    val dynamicIslandCloseDelayMs: Int = 150,
    val dynamicIslandHideWhenPaused: Boolean = false,
    val dynamicIslandShowOnlyWhenPlaying: Boolean = false,
    val dynamicIslandTrackNotification: Boolean = true,
    val performanceMode: String = "balanced",
    val perfHazeGlass: Boolean = true,
    val perfGlassRefraction: Boolean = true,
    val perfLyricsBlur: Boolean = true,
    val perfAnimatedAlbumArt: Boolean = false,
    val perfDynamicIslandMorph: Boolean = true,
    val perfHighRefreshRate: Boolean = true,
    val perfRealtimeSpectrum: Boolean = false,
    val perfStudioParticles: Boolean = false,
    val perfAutomixVisuals: Boolean = true,
    val profileActivityStatus: String = "listening",
    val stopMusicOnSwipeClose: Boolean = false,
    val updateNotificationsEnabled: Boolean = true,
    val streakReminderEnabled: Boolean = true,
    val offlineDownloadQuality: String = "super_saver",
    val offlineStorageQuota: String = "500mb",
    val smartAutoEvictEnabled: Boolean = true
)
