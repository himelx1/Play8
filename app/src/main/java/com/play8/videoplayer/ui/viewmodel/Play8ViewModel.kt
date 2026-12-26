package com.play8.videoplayer.ui.viewmodel

import android.app.Application
import android.content.ComponentName
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.PresetReverb
import android.net.Uri
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.play8.videoplayer.Play8App
import com.play8.videoplayer.data.db.AudioArtworkEntity
import com.play8.videoplayer.data.db.AudioPlaylistEntity
import com.play8.videoplayer.data.db.AudioPlaylistItemEntity
import com.play8.videoplayer.data.db.BlacklistedFolderEntity
import com.play8.videoplayer.data.db.ConvertedAudioEntity
import com.play8.videoplayer.data.db.CourseEntity
import com.play8.videoplayer.data.db.CourseLectureEntity
import com.play8.videoplayer.data.db.FavoriteEntity
import com.play8.videoplayer.data.db.PinnedFolderEntity
import com.play8.videoplayer.data.db.PlaybackHistoryEntity
import com.play8.videoplayer.data.db.PlaylistEntity
import com.play8.videoplayer.data.db.PlaylistItemEntity
import com.play8.videoplayer.data.db.ReminderEntity
import com.play8.videoplayer.data.db.StreamHistoryEntity
import com.play8.videoplayer.data.db.TrackSpeedEntity
import com.play8.videoplayer.data.db.VaultItemEntity
import com.play8.videoplayer.data.db.VideoBookmarkEntity
import com.play8.videoplayer.data.model.AudioConvertFormat
import com.play8.videoplayer.data.model.EqPreset
import com.play8.videoplayer.data.model.FolderSortOption
import com.play8.videoplayer.data.model.LyricLine
import com.play8.videoplayer.data.model.PlayMode
import com.play8.videoplayer.data.model.ResumePolicy
import com.play8.videoplayer.data.model.SortDirection
import com.play8.videoplayer.data.model.SortOption
import com.play8.videoplayer.data.model.SubtitleStyle
import com.play8.videoplayer.data.model.ThemePalette
import com.play8.videoplayer.data.model.VideoFolder
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.playback.Play8PlaybackService
import com.play8.videoplayer.util.AudioConverter
import com.play8.videoplayer.util.ReminderScheduler
import com.play8.videoplayer.util.ThemeGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Play8ViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as Play8App
    private val dao = app.database.dao()
    val preferences = app.preferences
    private val repository = app.repository

    private val _rawVideos = MutableStateFlow<List<VideoItem>>(emptyList())
    private val _audioFiles = MutableStateFlow<List<VideoItem>>(emptyList())
    private val _searchQuery = MutableStateFlow("")

    // Independent tab sort & grid states
    private val _videoSortOption = MutableStateFlow(preferences.getVideoSortOption())
    private val _videoSortDirection = MutableStateFlow(preferences.getVideoSortDirection())
    private val _isVideoGridMode = MutableStateFlow(preferences.isVideoGridMode())

    private val _folderSortOption = MutableStateFlow(preferences.getFolderSortOption())
    private val _folderSortDirection = MutableStateFlow(preferences.getFolderSortDirection())
    private val _isFolderGridMode = MutableStateFlow(preferences.isFolderGridMode())

    private val _isPlaylistGridMode = MutableStateFlow(preferences.isPlaylistGridMode())

    // Remembered sub-tabs for clean back navigation
    private val _musicSubTab = MutableStateFlow(0)
    private val _videoSubTab = MutableStateFlow(0)

    private val _isScanning = MutableStateFlow(false)
    private val _subtitleStyle = MutableStateFlow(preferences.getSubtitleStyle())
    private val _subtitleOffsetMs = MutableStateFlow(0L)
    private val _vaultUnlocked = MutableStateFlow(false)
    private val _bgAudioScreenOff = MutableStateFlow(preferences.isBgAudioScreenOff())
    private val _resumePolicy = MutableStateFlow(preferences.getResumePolicy())
    private val _doubleTapSkipSec = MutableStateFlow(preferences.getDoubleTapSkipSeconds())
    private val _crossfadeMs = MutableStateFlow(preferences.getCrossfadeMs())
    private val _autoHideWatched = MutableStateFlow(preferences.isAutoHideWatched())
    private val _rememberTrackSpeed = MutableStateFlow(preferences.isRememberTrackSpeed())
    private val _visualizerEnabled = MutableStateFlow(preferences.isVisualizerEnabled())

    // Gesture sensitivity
    private val _seekSens = MutableStateFlow(preferences.getSeekSensitivity())
    private val _volSens = MutableStateFlow(preferences.getVolSensitivity())
    private val _brightSens = MutableStateFlow(preferences.getBrightSensitivity())

    // 60/30/10 Theme & custom background
    private val _themePalette = MutableStateFlow(preferences.getThemePalette())
    private val _bgImageUri = MutableStateFlow(preferences.getBgImageUri())
    private val _bgDimAlpha = MutableStateFlow(preferences.getBgDimAlpha())

    // Playback queue & state
    private val _queue = MutableStateFlow<List<VideoItem>>(emptyList())
    private val _currentIndex = MutableStateFlow(0)
    private val _isPlaying = MutableStateFlow(false)
    private val _positionMs = MutableStateFlow(0L)
    private val _durationMs = MutableStateFlow(0L)
    private val _playMode = MutableStateFlow(PlayMode.SERIAL)
    private val _playbackSpeed = MutableStateFlow(1.0f)
    private val _playbackPitch = MutableStateFlow(1.0f)
    private val _controllerFlow = MutableStateFlow<MediaController?>(null)
    private val _isMiniVideoPopupVisible = MutableStateFlow(false)

    // Clipped course lecture state
    private val _activeLecture = MutableStateFlow<CourseLectureEntity?>(null)
    private val _lectureCompletedPrompt = MutableStateFlow<CourseLectureEntity?>(null)

    // Resume confirmation dialog state
    private val _pendingResumeMs = MutableStateFlow<Long?>(null)
    // A-B Repeat
    private val _abStartMs = MutableStateFlow<Long?>(null)
    private val _abEndMs = MutableStateFlow<Long?>(null)
    // Sleep timer
    private val _sleepRemainingMin = MutableStateFlow(0)
    private var sleepJob: Job? = null

    // Synced lyrics (.lrc)
    private val _currentLyrics = MutableStateFlow<List<LyricLine>>(emptyList())

    // Toast / status message
    private val _statusBanner = MutableStateFlow<String?>(null)

    // Audio Effects: 5-band EQ + BassBoost + Reverb + LoudnessEnhancer (Audio Boost up to 200%)
    private val _bassStrength = MutableStateFlow(0)
    private val _eqBandsDb = MutableStateFlow(listOf(0, 0, 0, 0, 0))
    private val _reverbEnabled = MutableStateFlow(false)
    private val _audioBoostPercent = MutableStateFlow(100)
    private val _activeEqPreset = MutableStateFlow(EqPreset.FLAT)
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var presetReverb: PresetReverb? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null

    // Audio Converter
    private val _conversionStatus = MutableStateFlow<String?>(null)
    private val _conversionProgress = MutableStateFlow(0f)
    private val _isConverting = MutableStateFlow(false)

    // Android 11+ delete requests
    private val _pendingVaultDeleteUri = MutableStateFlow<Uri?>(null)
    private val _pendingBatchDeleteUris = MutableStateFlow<List<Uri>>(emptyList())

    private var controllerFuture: ListenableFuture<MediaController>? = null

    val searchQuery = _searchQuery.asStateFlow()
    val videoSortOption = _videoSortOption.asStateFlow()
    val videoSortDirection = _videoSortDirection.asStateFlow()
    val isVideoGridMode = _isVideoGridMode.asStateFlow()
    val folderSortOption = _folderSortOption.asStateFlow()
    val folderSortDirection = _folderSortDirection.asStateFlow()
    val isFolderGridMode = _isFolderGridMode.asStateFlow()
    val isPlaylistGridMode = _isPlaylistGridMode.asStateFlow()
    val musicSubTab = _musicSubTab.asStateFlow()
    val videoSubTab = _videoSubTab.asStateFlow()

    val isScanning = _isScanning.asStateFlow()
    val subtitleStyle = _subtitleStyle.asStateFlow()
    val subtitleOffsetMs = _subtitleOffsetMs.asStateFlow()
    val vaultUnlocked = _vaultUnlocked.asStateFlow()
    val bgAudioScreenOff = _bgAudioScreenOff.asStateFlow()
    val resumePolicy = _resumePolicy.asStateFlow()
    val doubleTapSkipSec = _doubleTapSkipSec.asStateFlow()
    val crossfadeMs = _crossfadeMs.asStateFlow()
    val autoHideWatched = _autoHideWatched.asStateFlow()
    val rememberTrackSpeed = _rememberTrackSpeed.asStateFlow()
    val visualizerEnabled = _visualizerEnabled.asStateFlow()
    val seekSens = _seekSens.asStateFlow()
    val volSens = _volSens.asStateFlow()
    val brightSens = _brightSens.asStateFlow()
    val themePalette = _themePalette.asStateFlow()
    val bgImageUri = _bgImageUri.asStateFlow()
    val bgDimAlpha = _bgDimAlpha.asStateFlow()
    val audioFiles = _audioFiles.asStateFlow()
    val queue = _queue.asStateFlow()
    val currentIndex = _currentIndex.asStateFlow()
    val isPlaying = _isPlaying.asStateFlow()
    val positionMs = _positionMs.asStateFlow()
    val durationMs = _durationMs.asStateFlow()
    val playMode = _playMode.asStateFlow()
    val playbackSpeed = _playbackSpeed.asStateFlow()
    val playbackPitch = _playbackPitch.asStateFlow()
    val controllerFlow = _controllerFlow.asStateFlow()
    val isMiniVideoPopupVisible = _isMiniVideoPopupVisible.asStateFlow()
    val activeLecture = _activeLecture.asStateFlow()
    val lectureCompletedPrompt = _lectureCompletedPrompt.asStateFlow()
    val pendingResumeMs = _pendingResumeMs.asStateFlow()
    val abStartMs = _abStartMs.asStateFlow()
    val abEndMs = _abEndMs.asStateFlow()
    val sleepRemainingMin = _sleepRemainingMin.asStateFlow()
    val currentLyrics = _currentLyrics.asStateFlow()
    val statusBanner = _statusBanner.asStateFlow()
    val bassStrength = _bassStrength.asStateFlow()
    val eqBandsDb = _eqBandsDb.asStateFlow()
    val reverbEnabled = _reverbEnabled.asStateFlow()
    val audioBoostPercent = _audioBoostPercent.asStateFlow()
    val activeEqPreset = _activeEqPreset.asStateFlow()
    val conversionStatus = _conversionStatus.asStateFlow()
    val conversionProgress = _conversionProgress.asStateFlow()
    val isConverting = _isConverting.asStateFlow()
    val pendingVaultDeleteUri = _pendingVaultDeleteUri.asStateFlow()
    val pendingBatchDeleteUris = _pendingBatchDeleteUris.asStateFlow()

    val currentVideo: StateFlow<VideoItem?> = combine(_queue, _currentIndex) { q, i ->
        q.getOrNull(i)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val blacklist = dao.observeBlacklist().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val pinnedFolders = dao.observePinnedFolders().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val history = dao.observeHistory().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val watchedUris: StateFlow<Set<String>> = history
        .map { list -> list.filter { it.isWatched }.map { it.uriString }.toSet() }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptySet())
    val favorites = dao.observeFavorites().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val playlists = dao.observePlaylists().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val playlistItems = dao.observeAllPlaylistItems().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val audioPlaylists = dao.observeAudioPlaylists().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val audioPlaylistItems = dao.observeAllAudioPlaylistItems().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val audioArtworkMap: StateFlow<Map<String, String>> = dao.observeAudioArtwork()
        .map { list -> list.associate { it.uriString to it.artworkUri } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyMap())
    val vaultItems = dao.observeVaultItems().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val streamHistory = dao.observeStreamHistory().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val courses = dao.observeCourses().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allLectures = dao.observeAllLectures().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allBookmarks = dao.observeAllBookmarks().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val convertedAudio = dao.observeConvertedAudio().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val reminders = dao.observeReminders().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val videos: StateFlow<List<VideoItem>> = combine(
        _rawVideos, blacklist, _searchQuery, _videoSortOption, _videoSortDirection, _autoHideWatched, watchedUris
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val list = arr[0] as List<VideoItem>
        @Suppress("UNCHECKED_CAST")
        val bl = arr[1] as List<BlacklistedFolderEntity>
        val q = arr[2] as String
        val opt = arr[3] as SortOption
        val dir = arr[4] as SortDirection
        val hideWatched = arr[5] as Boolean
        @Suppress("UNCHECKED_CAST")
        val watched = arr[6] as Set<String>

        val blocked = bl.map { it.folderPath }.toSet()
        val visible = list.filter { it.folderPath !in blocked }
            .filter { !hideWatched || it.uriString !in watched }
            .filter { q.isBlank() || it.title.contains(q, true) || it.folderName.contains(q, true) }

        val sorted = when (opt) {
            SortOption.DEFAULT, SortOption.DATE -> visible.sortedBy { it.dateAddedSec }
            SortOption.SIZE -> visible.sortedBy { it.sizeBytes }
            SortOption.NAME -> visible.sortedBy { it.title.lowercase() }
            SortOption.LENGTH -> visible.sortedBy { it.durationMs }
        }
        val effectiveDir = if (opt == SortOption.DEFAULT) SortDirection.DESC else dir
        if (effectiveDir == SortDirection.DESC) sorted.reversed() else sorted
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val folders: StateFlow<List<VideoFolder>> = combine(
        _rawVideos, blacklist, pinnedFolders, _searchQuery, _folderSortOption, _folderSortDirection
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val list = arr[0] as List<VideoItem>
        @Suppress("UNCHECKED_CAST")
        val bl = arr[1] as List<BlacklistedFolderEntity>
        @Suppress("UNCHECKED_CAST")
        val pins = arr[2] as List<PinnedFolderEntity>
        val q = arr[3] as String
        val opt = arr[4] as FolderSortOption
        val dir = arr[5] as SortDirection

        val blocked = bl.map { it.folderPath }.toSet()
        val pinnedSet = pins.map { it.folderPath }.toSet()
        val visible = list.filter { it.folderPath !in blocked }.filter {
            q.isBlank() || it.title.contains(q, true) || it.folderName.contains(q, true)
        }
        val grouped = repository.groupByFolders(visible, pinnedSet)
        val sortedUnpinned = when (opt) {
            FolderSortOption.DEFAULT -> grouped.filter { !it.isPinned }.sortedBy { it.name.lowercase() }
            FolderSortOption.NEWEST_VIDEO -> grouped.filter { !it.isPinned }.sortedBy { it.newestDateSec }
            FolderSortOption.NAME -> grouped.filter { !it.isPinned }.sortedBy { it.name.lowercase() }
            FolderSortOption.COUNT -> grouped.filter { !it.isPinned }.sortedBy { it.count }
            FolderSortOption.SIZE -> grouped.filter { !it.isPinned }.sortedBy { it.totalSizeBytes }
        }
        val finalUnpinned = if (opt != FolderSortOption.DEFAULT && dir == SortDirection.DESC) sortedUnpinned.reversed() else sortedUnpinned
        val pinned = grouped.filter { it.isPinned }.sortedBy { it.name.lowercase() }
        pinned + finalUnpinned
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        connectController()
        startPoller()
    }

    private fun connectController() {
        val token = SessionToken(app, ComponentName(app, Play8PlaybackService::class.java))
        val future = MediaController.Builder(app, token).buildAsync()
        controllerFuture = future
        future.addListener({
            runCatching {
                val mc = future.get()
                mc.addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(playing: Boolean) { _isPlaying.value = playing }
                    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                        val idx = mc.currentMediaItemIndex
                        if (_playMode.value == PlayMode.STOP_AFTER && reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                            mc.pause()
                            mc.seekTo(0L)
                            return
                        }
                        if (idx in _queue.value.indices) {
                            _currentIndex.value = idx
                            val cur = _queue.value[idx]
                            if (cur.isAudio) loadLyricsForTrack(cur)
                            applyTrackSpeedOrDefault(cur, mc)
                        }
                        _abStartMs.value = null
                        _abEndMs.value = null
                        _subtitleOffsetMs.value = 0L
                    }
                    override fun onPlaybackStateChanged(state: Int) {
                        val lec = _activeLecture.value
                        if (state == Player.STATE_ENDED && lec != null) {
                            _lectureCompletedPrompt.value = lec
                        }
                        _durationMs.value = mc.duration.coerceAtLeast(0L)
                    }
                })
                _controllerFlow.value = mc
                attachAudioEffects()
            }
        }, MoreExecutors.directExecutor())
    }

    private fun attachAudioEffects() {
        runCatching {
            bassBoost = BassBoost(0, 0).apply { enabled = true }
            equalizer = Equalizer(0, 0).apply { enabled = true }
            presetReverb = PresetReverb(0, 0).apply { preset = PresetReverb.PRESET_MEDIUMROOM; enabled = false }
            loudnessEnhancer = LoudnessEnhancer(0).apply { enabled = true; setTargetGain(0) }
        }
    }

    private fun startPoller() {
        viewModelScope.launch {
            var tick = 0
            while (true) {
                val mc = _controllerFlow.value
                if (mc != null) {
                    val pos = mc.currentPosition.coerceAtLeast(0L)
                    val dur = (_activeLecture.value?.let { it.endMs - it.startMs }
                        ?: mc.duration.coerceAtLeast(currentVideo.value?.durationMs ?: 0L)).coerceAtLeast(0L)
                    _positionMs.value = pos
                    _durationMs.value = dur

                    val a = _abStartMs.value
                    val b = _abEndMs.value
                    if (a != null && b != null && b > a && pos >= b && mc.isPlaying) {
                        mc.seekTo(a)
                    }

                    // Crossfade effect near end of audio track
                    val cf = _crossfadeMs.value
                    val cur = currentVideo.value
                    if (cf > 0 && cur?.isAudio == true && dur > cf * 2 && mc.isPlaying) {
                        val remaining = dur - pos
                        if (remaining in 1..cf.toLong()) {
                            mc.volume = (remaining.toFloat() / cf.toFloat()).coerceIn(0.05f, 1f)
                        } else if (pos in 0..cf.toLong()) {
                            mc.volume = (pos.toFloat() / cf.toFloat()).coerceIn(0.15f, 1f)
                        } else if (mc.volume < 0.99f) {
                            mc.volume = 1f
                        }
                    } else if (mc.volume < 0.99f) {
                        mc.volume = 1f
                    }

                    tick++
                    if (tick % 8 == 0 && mc.isPlaying && _activeLecture.value == null) {
                        currentVideo.value?.let { v ->
                            val isWatched = dur > 0L && (pos.toFloat() / dur.toFloat()) >= 0.90f
                            saveHistory(v.uriString, v.title, pos, dur, v.isNetworkStream, isWatched)
                        }
                    }
                }
                delay(350L)
            }
        }
    }

    private fun applyTrackSpeedOrDefault(item: VideoItem, mc: MediaController) {
        viewModelScope.launch {
            if (_rememberTrackSpeed.value && item.isAudio) {
                val mem = dao.getTrackSpeed(item.uriString)
                if (mem != null) {
                    _playbackSpeed.value = mem.speed
                    _playbackPitch.value = mem.pitch
                    mc.playbackParameters = PlaybackParameters(mem.speed, mem.pitch)
                    return@launch
                }
            }
            val preset = if (item.isAudio) _activeEqPreset.value else EqPreset.FLAT
            _playbackSpeed.value = preset.speed
            _playbackPitch.value = preset.pitch
            mc.playbackParameters = PlaybackParameters(preset.speed, preset.pitch)
        }
    }

    fun playQueue(items: List<VideoItem>, startIndex: Int = 0, startAtMs: Long? = null) {
        if (items.isEmpty()) return
        _activeLecture.value = null
        _lectureCompletedPrompt.value = null
        val safeIdx = startIndex.coerceIn(0, items.lastIndex)
        _queue.value = items
        _currentIndex.value = safeIdx
        _isMiniVideoPopupVisible.value = false
        val target = items[safeIdx]
        _abStartMs.value = null
        _abEndMs.value = null
        _subtitleOffsetMs.value = 0L
        if (target.isAudio) loadLyricsForTrack(target) else _currentLyrics.value = emptyList()

        viewModelScope.launch {
            val saved = if (target.isNetworkStream || startAtMs != null) 0L else (dao.getHistory(target.uriString)?.positionMs ?: 0L)
            val mc = _controllerFlow.value ?: return@launch
            mc.volume = 1f
            mc.setMediaItems(items.map { buildMediaItem(it) }, safeIdx, startAtMs ?: 0L)
            applyTrackSpeedOrDefault(target, mc)
            applyPlayModeToController(mc, _playMode.value)
            mc.prepare()

            if (startAtMs == null && saved > 3000L && !target.isNetworkStream && !target.isAudio && saved < target.durationMs - 2000L) {
                when (_resumePolicy.value) {
                    ResumePolicy.ALWAYS_RESUME -> { mc.seekTo(saved); mc.play() }
                    ResumePolicy.ALWAYS_RESTART -> { mc.seekTo(0L); mc.play() }
                    ResumePolicy.ASK -> {
                        _pendingResumeMs.value = saved
                        mc.pause()
                    }
                }
            } else {
                mc.play()
            }
        }
    }

    // Properly clipped Course Lecture playback (shows 00:00 / lectureDuration only!)
    fun playClippedLecture(sourceVideo: VideoItem, lecture: CourseLectureEntity) {
        _activeLecture.value = lecture
        _lectureCompletedPrompt.value = null
        val clippedItem = sourceVideo.copy(
            title = lecture.title,
            durationMs = (lecture.endMs - lecture.startMs).coerceAtLeast(1000L)
        )
        _queue.value = listOf(clippedItem)
        _currentIndex.value = 0
        _isMiniVideoPopupVisible.value = false
        _abStartMs.value = null
        _abEndMs.value = null
        _playbackSpeed.value = 1.0f
        _playbackPitch.value = 1.0f

        viewModelScope.launch {
            val mc = _controllerFlow.value ?: return@launch
            mc.volume = 1f
            mc.setMediaItem(buildMediaItem(sourceVideo, clipStartMs = lecture.startMs, clipEndMs = lecture.endMs))
            mc.playbackParameters = PlaybackParameters(1.0f, 1.0f)
            mc.repeatMode = Player.REPEAT_MODE_OFF
            mc.prepare()
            mc.play()
        }
    }

    fun dismissLectureCompletedPrompt(markComplete: Boolean) {
        val lec = _lectureCompletedPrompt.value
        _lectureCompletedPrompt.value = null
        if (markComplete && lec != null) {
            setLectureCompleted(lec.id, true)
        }
    }

    // Play Next & Add to Queue without interrupting current playback
    fun enqueuePlayNext(item: VideoItem) {
        val mc = _controllerFlow.value
        if (mc == null || _queue.value.isEmpty()) {
            playQueue(listOf(item), 0)
            return
        }
        val insertIdx = (_currentIndex.value + 1).coerceAtMost(_queue.value.size)
        val updated = _queue.value.toMutableList().apply { add(insertIdx, item) }
        _queue.value = updated
        mc.addMediaItem(insertIdx, buildMediaItem(item))
        showBanner("Playing next: ${item.title}")
    }

    fun enqueueAddToEnd(item: VideoItem) {
        val mc = _controllerFlow.value
        if (mc == null || _queue.value.isEmpty()) {
            playQueue(listOf(item), 0)
            return
        }
        _queue.value = _queue.value + item
        mc.addMediaItem(buildMediaItem(item))
        showBanner("Added to queue: ${item.title}")
    }

    fun setMiniVideoPopupVisible(visible: Boolean) { _isMiniVideoPopupVisible.value = visible }

    fun stopAndClearQueue() {
        _controllerFlow.value?.stop()
        _controllerFlow.value?.clearMediaItems()
        _queue.value = emptyList()
        _currentIndex.value = 0
        _isPlaying.value = false
        _activeLecture.value = null
        _isMiniVideoPopupVisible.value = false
    }

    fun resolveResumeChoice(resume: Boolean, rememberChoice: Boolean) {
        val pos = _pendingResumeMs.value ?: 0L
        _pendingResumeMs.value = null
        if (rememberChoice) {
            setResumePolicy(if (resume) ResumePolicy.ALWAYS_RESUME else ResumePolicy.ALWAYS_RESTART)
        }
        val mc = _controllerFlow.value ?: return
        mc.seekTo(if (resume) pos else 0L)
        mc.play()
    }

    private fun buildMediaItem(
        v: VideoItem,
        clipStartMs: Long? = null,
        clipEndMs: Long? = null
    ): MediaItem {
        val meta = MediaMetadata.Builder()
            .setTitle(v.title)
            .setArtist(if (v.isAudio && v.artistName.isNotBlank()) v.artistName else v.folderName)
            .apply { v.albumArtUri?.let { setArtworkUri(Uri.parse(it)) } }
            .build()
        val b = MediaItem.Builder()
            .setMediaId(v.uriString)
            .setUri(v.uriString)
            .setMediaMetadata(meta)
        if (clipStartMs != null && clipEndMs != null && clipEndMs > clipStartMs) {
            b.setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(clipStartMs.coerceAtLeast(0L))
                    .setEndPositionMs(clipEndMs)
                    .build()
            )
        }
        v.subtitleUriString?.let { sub ->
            val mime = when {
                sub.endsWith(".vtt", true) -> MimeTypes.TEXT_VTT
                sub.endsWith(".ass", true) || sub.endsWith(".ssa", true) -> MimeTypes.TEXT_SSA
                else -> MimeTypes.APPLICATION_SUBRIP
            }
            b.setSubtitleConfigurations(
                listOf(MediaItem.SubtitleConfiguration.Builder(Uri.parse(sub)).setMimeType(mime).setSelectionFlags(C.SELECTION_FLAG_DEFAULT).build())
            )
        }
        return b.build()
    }

    fun attachExternalSubtitle(uriStr: String) {
        val q = _queue.value.toMutableList()
        val idx = _currentIndex.value
        val cur = q.getOrNull(idx) ?: return
        val updated = cur.copy(subtitleUriString = uriStr)
        q[idx] = updated
        _queue.value = q
        val mc = _controllerFlow.value ?: return
        val pos = mc.currentPosition
        mc.replaceMediaItem(idx, buildMediaItem(updated))
        mc.seekTo(idx, pos)
        mc.prepare()
        mc.play()
        showBanner("Subtitle attached")
    }

    // Smart Subtitle Sync offset (-5s to +5s)
    fun shiftSubtitleOffset(deltaMs: Long) {
        val next = (_subtitleOffsetMs.value + deltaMs).coerceIn(-5000L, 5000L)
        _subtitleOffsetMs.value = next
        showBanner("Subtitle sync: ${if (next >= 0) "+" else ""}${next / 1000.0}s")
    }

    // Synced Lyrics (.lrc)
    private fun loadLyricsForTrack(track: VideoItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val lrcFile = repository.findSidecarLyrics(track.path)
            if (lrcFile != null) {
                val parsed = parseLrc(runCatching { lrcFile.readText() }.getOrDefault(""))
                _currentLyrics.value = parsed
            } else {
                _currentLyrics.value = emptyList()
            }
        }
    }

    fun importLyricsUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val text = runCatching {
                app.contentResolver.openInputStream(uri)?.bufferedReader()?.readText().orEmpty()
            }.getOrDefault("")
            val parsed = parseLrc(text)
            _currentLyrics.value = parsed
            showBanner(if (parsed.isNotEmpty()) "Loaded ${parsed.size} lyric lines" else "No timed lines found in .lrc")
        }
    }

    private fun parseLrc(content: String): List<LyricLine> {
        val regex = Regex("\\[(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?](.*)")
        return content.lines().mapNotNull { line ->
            val m = regex.find(line.trim()) ?: return@mapNotNull null
            val min = m.groupValues[1].toLongOrNull() ?: return@mapNotNull null
            val sec = m.groupValues[2].toLongOrNull() ?: return@mapNotNull null
            val fracRaw = m.groupValues[3]
            val ms = when (fracRaw.length) {
                1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
                2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                3 -> fracRaw.toLongOrNull() ?: 0L
                else -> 0L
            }
            val text = m.groupValues[4].trim()
            if (text.isEmpty()) null else LyricLine(min * 60_000L + sec * 1000L + ms, text)
        }.sortedBy { it.timestampMs }
    }

    fun cyclePlayMode() {
        val next = when (_playMode.value) {
            PlayMode.SERIAL -> PlayMode.SHUFFLE
            PlayMode.SHUFFLE -> PlayMode.LOOP_ONE
            PlayMode.LOOP_ONE -> PlayMode.STOP_AFTER
            PlayMode.STOP_AFTER -> PlayMode.SERIAL
        }
        _playMode.value = next
        _controllerFlow.value?.let { applyPlayModeToController(it, next) }
    }

    private fun applyPlayModeToController(mc: MediaController, mode: PlayMode) {
        when (mode) {
            PlayMode.SERIAL -> { mc.shuffleModeEnabled = false; mc.repeatMode = Player.REPEAT_MODE_ALL }
            PlayMode.SHUFFLE -> { mc.shuffleModeEnabled = true; mc.repeatMode = Player.REPEAT_MODE_ALL }
            PlayMode.LOOP_ONE -> { mc.shuffleModeEnabled = false; mc.repeatMode = Player.REPEAT_MODE_ONE }
            PlayMode.STOP_AFTER -> { mc.shuffleModeEnabled = false; mc.repeatMode = Player.REPEAT_MODE_OFF }
        }
    }

    fun togglePlayPause() { _controllerFlow.value?.let { if (it.isPlaying) it.pause() else it.play() } }
    fun seekTo(ms: Long) { _controllerFlow.value?.seekTo(ms.coerceAtLeast(0L)); _positionMs.value = ms.coerceAtLeast(0L) }
    fun skipBy(deltaMs: Long) {
        val mc = _controllerFlow.value ?: return
        val d = _durationMs.value.coerceAtLeast(0L)
        val target = (mc.currentPosition + deltaMs).coerceIn(0L, if (d > 0L) d else Long.MAX_VALUE)
        mc.seekTo(target)
        _positionMs.value = target
    }
    fun playNext() { _controllerFlow.value?.let { if (it.hasNextMediaItem()) it.seekToNextMediaItem() } }
    fun playPrevious() { _controllerFlow.value?.let { if (it.hasPreviousMediaItem()) it.seekToPreviousMediaItem() else it.seekTo(0L) } }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = ((speed * 20).toInt() / 20f).coerceIn(0.25f, 4.0f)
        _playbackSpeed.value = clamped
        _controllerFlow.value?.playbackParameters = PlaybackParameters(clamped, _playbackPitch.value)
        currentVideo.value?.let { v ->
            if (_rememberTrackSpeed.value && v.isAudio) {
                viewModelScope.launch { dao.upsertTrackSpeed(TrackSpeedEntity(v.uriString, clamped, _playbackPitch.value, System.currentTimeMillis())) }
            }
        }
    }

    fun setPlaybackPitch(pitch: Float) {
        val clamped = ((pitch * 20).toInt() / 20f).coerceIn(0.5f, 2.0f)
        _playbackPitch.value = clamped
        _controllerFlow.value?.playbackParameters = PlaybackParameters(_playbackSpeed.value, clamped)
        currentVideo.value?.let { v ->
            if (_rememberTrackSpeed.value && v.isAudio) {
                viewModelScope.launch { dao.upsertTrackSpeed(TrackSpeedEntity(v.uriString, _playbackSpeed.value, clamped, System.currentTimeMillis())) }
            }
        }
    }

    fun toggleAbPoint() {
        val pos = _positionMs.value
        when {
            _abStartMs.value == null -> _abStartMs.value = pos
            _abEndMs.value == null && pos > _abStartMs.value!! -> _abEndMs.value = pos
            else -> { _abStartMs.value = null; _abEndMs.value = null }
        }
    }

    fun setSleepTimer(minutes: Int) {
        sleepJob?.cancel()
        _sleepRemainingMin.value = minutes
        if (minutes <= 0) return
        sleepJob = viewModelScope.launch {
            var left = minutes
            while (left > 0) {
                delay(60_000L)
                left--
                _sleepRemainingMin.value = left
            }
            _controllerFlow.value?.pause()
        }
    }

    // Audio Boost up to 200% (LoudnessEnhancer: 0..1000 mB boost)
    fun setAudioBoostPercent(percent: Int) {
        val clamped = percent.coerceIn(100, 200)
        _audioBoostPercent.value = clamped
        val gainMb = (clamped - 100) * 10
        runCatching { loudnessEnhancer?.setTargetGain(gainMb) }
    }

    fun setBassStrength(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        _bassStrength.value = clamped
        runCatching { bassBoost?.setStrength(clamped.toShort()) }
    }

    fun setEqBand(bandIndex: Int, dbLevel: Int) {
        val updated = _eqBandsDb.value.toMutableList()
        if (bandIndex in updated.indices) {
            updated[bandIndex] = dbLevel.coerceIn(-12, 12)
            _eqBandsDb.value = updated
            applyEqualizerBands(updated)
        }
    }

    fun setReverbEnabled(enabled: Boolean) {
        _reverbEnabled.value = enabled
        runCatching {
            presetReverb?.preset = PresetReverb.PRESET_LARGEHALL
            presetReverb?.enabled = enabled
        }
    }

    fun applyEqPreset(preset: EqPreset) {
        _activeEqPreset.value = preset
        _eqBandsDb.value = preset.bandsDb
        applyEqualizerBands(preset.bandsDb)
        setBassStrength(preset.bass)
        setReverbEnabled(preset.reverb)
        _playbackSpeed.value = preset.speed
        _playbackPitch.value = preset.pitch
        _controllerFlow.value?.playbackParameters = PlaybackParameters(preset.speed, preset.pitch)
    }

    private fun applyEqualizerBands(bandsDb: List<Int>) {
        runCatching {
            val eq = equalizer ?: return
            val count = eq.numberOfBands.toInt()
            val range = eq.bandLevelRange
            val minMb = range[0].toInt()
            val maxMb = range[1].toInt()
            for (i in 0 until minOf(count, bandsDb.size)) {
                val mb = (bandsDb[i] * 100).coerceIn(minMb, maxMb)
                eq.setBandLevel(i.toShort(), mb.toShort())
            }
        }
    }

    fun refreshMedia() {
        viewModelScope.launch {
            _isScanning.value = true
            _rawVideos.value = repository.scanVideos()
            _audioFiles.value = repository.scanAudio()
            _isScanning.value = false
        }
    }

    fun requestDeleteVideos(videos: List<VideoItem>) {
        val uris = videos.filter { !it.isNetworkStream && !it.isVaultItem }.map { Uri.parse(it.uriString) }
        if (uris.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            _pendingBatchDeleteUris.value = uris
        } else {
            viewModelScope.launch {
                uris.forEach { u -> runCatching { app.contentResolver.delete(u, null, null) } }
                refreshMedia()
            }
        }
    }
    fun clearPendingBatchDeleteUris() { _pendingBatchDeleteUris.value = emptyList(); refreshMedia() }

    // Independent Tab Sort / Grid / SubTab setters
    fun setSearchQuery(q: String) { _searchQuery.value = q }
    fun setMusicSubTab(tab: Int) { _musicSubTab.value = tab }
    fun setVideoSubTab(tab: Int) { _videoSubTab.value = tab }

    fun setVideoSortOption(o: SortOption) {
        _videoSortOption.value = o; preferences.setVideoSortOption(o)
        if (o == SortOption.DEFAULT) { _videoSortDirection.value = SortDirection.DESC; preferences.setVideoSortDirection(SortDirection.DESC) }
    }
    fun toggleVideoSortDirection() {
        val next = if (_videoSortDirection.value == SortDirection.DESC) SortDirection.ASC else SortDirection.DESC
        _videoSortDirection.value = next; preferences.setVideoSortDirection(next)
    }
    fun toggleVideoGridMode() { val n = !_isVideoGridMode.value; _isVideoGridMode.value = n; preferences.setVideoGridMode(n) }

    fun setFolderSortOption(o: FolderSortOption) {
        _folderSortOption.value = o; preferences.setFolderSortOption(o)
        if (o == FolderSortOption.DEFAULT) { _folderSortDirection.value = SortDirection.DESC; preferences.setFolderSortDirection(SortDirection.DESC) }
    }
    fun toggleFolderSortDirection() {
        val next = if (_folderSortDirection.value == SortDirection.DESC) SortDirection.ASC else SortDirection.DESC
        _folderSortDirection.value = next; preferences.setFolderSortDirection(next)
    }
    fun toggleFolderGridMode() { val n = !_isFolderGridMode.value; _isFolderGridMode.value = n; preferences.setFolderGridMode(n) }

    fun togglePlaylistGridMode() { val n = !_isPlaylistGridMode.value; _isPlaylistGridMode.value = n; preferences.setPlaylistGridMode(n) }

    fun setBgAudioScreenOff(v: Boolean) { _bgAudioScreenOff.value = v; preferences.setBgAudioScreenOff(v) }
    fun setResumePolicy(p: ResumePolicy) { _resumePolicy.value = p; preferences.setResumePolicy(p) }
    fun setDoubleTapSkipSec(sec: Int) { _doubleTapSkipSec.value = sec; preferences.setDoubleTapSkipSeconds(sec) }
    fun setCrossfadeMs(ms: Int) { _crossfadeMs.value = ms; preferences.setCrossfadeMs(ms) }
    fun setAutoHideWatched(v: Boolean) { _autoHideWatched.value = v; preferences.setAutoHideWatched(v) }
    fun setRememberTrackSpeed(v: Boolean) { _rememberTrackSpeed.value = v; preferences.setRememberTrackSpeed(v) }
    fun setVisualizerEnabled(v: Boolean) { _visualizerEnabled.value = v; preferences.setVisualizerEnabled(v) }
    fun setSeekSensitivity(v: Float) { _seekSens.value = v; preferences.setSeekSensitivity(v) }
    fun setVolSensitivity(v: Float) { _volSens.value = v; preferences.setVolSensitivity(v) }
    fun setBrightSensitivity(v: Float) { _brightSens.value = v; preferences.setBrightSensitivity(v) }
    fun updateSubtitleStyle(s: SubtitleStyle) { _subtitleStyle.value = s; preferences.setSubtitleStyle(s) }

    // 60/30/10 Theme Studio (Light & Dark + HEX)
    fun setThemePalette(p: ThemePalette) { _themePalette.value = p; preferences.setThemePalette(p) }
    fun generateSmartTheme(lock60: Boolean, lock30: Boolean, lock10: Boolean, isLight: Boolean = _themePalette.value.isLight) {
        setThemePalette(ThemeGenerator.generate(_themePalette.value, lock60, lock30, lock10, isLight))
    }
    fun setBgImageUri(uri: String?) { _bgImageUri.value = uri; preferences.setBgImageUri(uri) }
    fun setBgDimAlpha(a: Float) { _bgDimAlpha.value = a; preferences.setBgDimAlpha(a) }

    fun pauseIfNotBgAllowed() {
        if (!_bgAudioScreenOff.value && currentVideo.value?.isAudio != true) {
            _controllerFlow.value?.pause()
        }
    }

    fun showBanner(msg: String) {
        viewModelScope.launch {
            _statusBanner.value = msg
            delay(2200L)
            if (_statusBanner.value == msg) _statusBanner.value = null
        }
    }

    // History & Watched
    fun saveHistory(uri: String, title: String, pos: Long, dur: Long, isStream: Boolean, isWatched: Boolean = false) {
        if (dur <= 0L && !isStream) return
        viewModelScope.launch {
            val prev = dao.getHistory(uri)?.isWatched ?: false
            dao.upsertHistory(PlaybackHistoryEntity(uri, title, pos, dur, System.currentTimeMillis(), isStream, prev || isWatched))
        }
    }
    fun toggleWatched(uri: String, title: String, dur: Long, watched: Boolean) {
        viewModelScope.launch {
            val existing = dao.getHistory(uri)
            if (existing != null) dao.setWatched(uri, watched)
            else dao.upsertHistory(PlaybackHistoryEntity(uri, title, 0L, dur, System.currentTimeMillis(), false, watched))
        }
    }
    fun clearHistory() { viewModelScope.launch { dao.clearHistory() } }

    // Favorites
    fun toggleFavorite(v: VideoItem, isFav: Boolean) {
        viewModelScope.launch {
            if (isFav) dao.removeFavorite(v.uriString)
            else dao.addFavorite(FavoriteEntity(v.uriString, v.title, v.durationMs, v.sizeBytes, v.folderName, System.currentTimeMillis()))
        }
    }

    // Video Playlists (with Cover + Reorder)
    fun createPlaylist(name: String, coverUri: String? = null) {
        if (name.isBlank()) return
        viewModelScope.launch { dao.insertPlaylist(PlaylistEntity(name = name.trim(), coverUri = coverUri, createdAt = System.currentTimeMillis())) }
    }
    fun renamePlaylist(id: Long, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch { dao.renamePlaylist(id, newName.trim()) }
    }
    fun updatePlaylistCover(id: Long, coverUri: String?) {
        viewModelScope.launch { dao.updatePlaylistCover(id, coverUri) }
    }
    fun deletePlaylist(p: PlaylistEntity) { viewModelScope.launch { dao.deletePlaylist(p) } }
    fun addToPlaylist(playlistId: Long, v: VideoItem) {
        viewModelScope.launch {
            val nextIdx = playlistItems.value.count { it.playlistId == playlistId }
            dao.addToPlaylist(PlaylistItemEntity(playlistId, v.uriString, v.title, v.durationMs, nextIdx, System.currentTimeMillis()))
        }
    }
    fun removeFromPlaylist(playlistId: Long, uri: String) {
        viewModelScope.launch { dao.removeFromPlaylist(playlistId, uri) }
    }
    fun reorderPlaylistItems(playlistId: Long, orderedUris: List<String>) {
        viewModelScope.launch {
            orderedUris.forEachIndexed { idx, uri -> dao.updatePlaylistItemOrder(playlistId, uri, idx) }
        }
    }

    // Audio Playlists & Stories (with Cover + Reorder)
    fun createAudioPlaylist(name: String, isStory: Boolean = false, coverUri: String? = null) {
        if (name.isBlank()) return
        viewModelScope.launch {
            dao.insertAudioPlaylist(AudioPlaylistEntity(name = name.trim(), isStoryCollection = isStory, coverUri = coverUri, createdAt = System.currentTimeMillis()))
        }
    }
    fun renameAudioPlaylist(id: Long, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch { dao.renameAudioPlaylist(id, newName.trim()) }
    }
    fun updateAudioPlaylistCover(id: Long, coverUri: String?) {
        viewModelScope.launch { dao.updateAudioPlaylistCover(id, coverUri) }
    }
    fun deleteAudioPlaylist(p: AudioPlaylistEntity) { viewModelScope.launch { dao.deleteAudioPlaylist(p) } }
    fun addToAudioPlaylist(playlistId: Long, a: VideoItem) {
        viewModelScope.launch {
            val nextIdx = audioPlaylistItems.value.count { it.playlistId == playlistId }
            dao.addToAudioPlaylist(AudioPlaylistItemEntity(playlistId, a.uriString, a.title, a.artistName.ifBlank { a.folderName }, a.durationMs, nextIdx, System.currentTimeMillis()))
        }
    }
    fun removeFromAudioPlaylist(playlistId: Long, uri: String) {
        viewModelScope.launch { dao.removeFromAudioPlaylist(playlistId, uri) }
    }
    fun reorderAudioPlaylistItems(playlistId: Long, orderedUris: List<String>) {
        viewModelScope.launch {
            orderedUris.forEachIndexed { idx, uri -> dao.updateAudioPlaylistItemOrder(playlistId, uri, idx) }
        }
    }

    // Video Bookmarks / Chapters
    fun addBookmark(videoUri: String, label: String, positionMs: Long) {
        viewModelScope.launch {
            dao.upsertBookmark(VideoBookmarkEntity(videoUri = videoUri, label = label.ifBlank { "Bookmark" }, positionMs = positionMs, createdAt = System.currentTimeMillis()))
            showBanner("Bookmark saved")
        }
    }
    fun renameBookmark(id: Long, label: String) {
        viewModelScope.launch { dao.renameBookmark(id, label.trim()) }
    }
    fun deleteBookmark(b: VideoBookmarkEntity) {
        viewModelScope.launch { dao.deleteBookmark(b) }
    }

    // Custom Image / GIF artwork for any audio track
    fun setAudioArtwork(trackUri: String, artworkUri: String) {
        viewModelScope.launch { dao.upsertAudioArtwork(AudioArtworkEntity(trackUri, artworkUri)) }
    }

    // Folder Blacklist, Pinning & Device Rename
    fun hideFolder(folder: VideoFolder) { viewModelScope.launch { dao.blacklistFolder(BlacklistedFolderEntity(folder.path, folder.name)) } }
    fun unhideFolder(path: String) { viewModelScope.launch { dao.unblacklistFolder(path) } }
    fun togglePinFolder(folder: VideoFolder) {
        viewModelScope.launch {
            if (folder.isPinned) dao.unpinFolder(folder.path)
            else dao.pinFolder(PinnedFolderEntity(folder.path, System.currentTimeMillis()))
        }
    }
    fun renameFolder(folder: VideoFolder, newName: String) {
        viewModelScope.launch {
            val ok = repository.renameFolderOnDevice(folder.path, newName)
            showBanner(if (ok) "Folder renamed" else "Could not rename folder (scoped storage restriction)")
            if (ok) refreshMedia()
        }
    }

    // True Vault Move
    fun moveToVault(video: VideoItem) {
        viewModelScope.launch {
            val (copied, needsDeleteUri) = repository.moveVideoToVault(video)
            if (copied && needsDeleteUri != null) _pendingVaultDeleteUri.value = needsDeleteUri
            if (copied) refreshMedia()
        }
    }
    fun clearPendingVaultDeleteUri() { _pendingVaultDeleteUri.value = null; refreshMedia() }
    fun deleteVaultItem(item: VaultItemEntity) { viewModelScope.launch { repository.deleteFromVault(item) } }
    fun unlockVault() { _vaultUnlocked.value = true }
    fun lockVault() { _vaultUnlocked.value = false }
    fun vaultToVideoItem(e: VaultItemEntity) = VideoItem(
        e.id, e.title, Uri.fromFile(java.io.File(e.privateFilePath)).toString(),
        e.privateFilePath, "Vault", "vault", e.durationMs, e.sizeBytes, 0, 0, e.addedAt / 1000L, isVaultItem = true
    )

    // Courses
    fun createFixedCourse(video: VideoItem, courseTitle: String, lectureMinutes: Int, deadlineAtMs: Long = 0L, coverUri: String? = null, ringtoneUri: String? = null) {
        if (lectureMinutes <= 0 || video.durationMs < 30 * 60_000L) return
        viewModelScope.launch {
            val courseId = dao.insertCourse(
                CourseEntity(title = courseTitle.ifBlank { video.title }, sourceUri = video.uriString, sourceTitle = video.title, totalDurationMs = video.durationMs, deadlineAtMs = deadlineAtMs, coverUri = coverUri, createdAt = System.currentTimeMillis())
            )
            val stepMs = lectureMinutes * 60_000L
            val lectures = mutableListOf<CourseLectureEntity>()
            var start = 0L
            var idx = 0
            while (start < video.durationMs) {
                val end = (start + stepMs).coerceAtMost(video.durationMs)
                lectures.add(CourseLectureEntity(courseId = courseId, orderIndex = idx, title = "Lecture ${idx + 1}", startMs = start, endMs = end))
                start = end
                idx++
            }
            dao.insertLectures(lectures)
            if (deadlineAtMs > System.currentTimeMillis()) {
                ReminderScheduler.schedule(app, (courseId + 9000).toInt(), courseTitle, "Course deadline reminder", deadlineAtMs, true, ringtoneUri)
            }
        }
    }

    fun createCustomCourse(video: VideoItem, courseTitle: String, chapters: List<Triple<String, Long, Long>>, deadlineAtMs: Long = 0L, coverUri: String? = null, ringtoneUri: String? = null) {
        if (chapters.isEmpty() || video.durationMs < 30 * 60_000L) return
        viewModelScope.launch {
            val courseId = dao.insertCourse(
                CourseEntity(title = courseTitle.ifBlank { video.title }, sourceUri = video.uriString, sourceTitle = video.title, totalDurationMs = video.durationMs, deadlineAtMs = deadlineAtMs, coverUri = coverUri, createdAt = System.currentTimeMillis())
            )
            dao.insertLectures(chapters.mapIndexed { idx, (t, s, e) ->
                CourseLectureEntity(courseId = courseId, orderIndex = idx, title = t.ifBlank { "Chapter ${idx + 1}" }, startMs = s, endMs = e)
            })
            if (deadlineAtMs > System.currentTimeMillis()) {
                ReminderScheduler.schedule(app, (courseId + 9000).toInt(), courseTitle, "Course deadline reminder", deadlineAtMs, true, ringtoneUri)
            }
        }
    }

    fun updateCourse(courseId: Long, newTitle: String, deadlineAtMs: Long) {
        viewModelScope.launch { dao.updateCourse(courseId, newTitle.trim(), deadlineAtMs) }
    }
    fun updateCourseCover(courseId: Long, coverUri: String?) {
        viewModelScope.launch { dao.updateCourseCover(courseId, coverUri) }
    }
    fun setLectureCompleted(lectureId: Long, done: Boolean) { viewModelScope.launch { dao.setLectureCompleted(lectureId, done) } }
    fun deleteCourse(c: CourseEntity) { viewModelScope.launch { dao.deleteLecturesForCourse(c.id); dao.deleteCourse(c) } }

    // Reminders / Alarms with Date, Time & Built-in Ringtone!
    fun scheduleReminder(title: String, note: String, minutesFromNow: Int, isAlarm: Boolean) {
        scheduleReminderAt(title, note, System.currentTimeMillis() + minutesFromNow * 60_000L, isAlarm, null)
    }

    fun scheduleReminderAt(title: String, note: String, triggerMs: Long, isAlarm: Boolean, ringtoneUri: String? = null) {
        viewModelScope.launch {
            val id = dao.insertReminder(ReminderEntity(title = title, note = note, triggerAtMs = triggerMs, isAlarm = isAlarm, ringtoneUri = ringtoneUri))
            ReminderScheduler.schedule(app, id.toInt(), title, note, triggerMs, isAlarm, ringtoneUri)
            showBanner(if (isAlarm) "Alarm scheduled" else "Reminder scheduled")
        }
    }
    fun deleteReminder(r: ReminderEntity) { viewModelScope.launch { dao.deleteReminder(r) } }

    // Stream URL
    fun saveAndPlayStream(url: String): VideoItem {
        val clean = url.trim()
        val label = Uri.parse(clean).lastPathSegment?.takeIf { it.isNotBlank() } ?: "Stream"
        viewModelScope.launch { dao.insertStreamHistory(StreamHistoryEntity(clean, label, System.currentTimeMillis())) }
        return VideoItem(clean.hashCode().toLong(), label, clean, clean, "Stream", "stream", 0L, 0L, 0, 0, System.currentTimeMillis() / 1000L, isNetworkStream = true)
    }
    fun deleteStreamHistory(url: String) { viewModelScope.launch { dao.deleteStreamHistory(url) } }

    // Real Video-to-Audio Converter
    fun convertVideoToAudio(uriString: String, title: String, format: AudioConvertFormat) {
        if (_isConverting.value) return
        viewModelScope.launch {
            _isConverting.value = true
            _conversionProgress.value = 0.05f
            _conversionStatus.value = "Converting $title to ${format.label}…"
            val res = AudioConverter.extractAudio(app, Uri.parse(uriString), title, format) { p ->
                _conversionProgress.value = p
            }
            res.onSuccess { (savedPath, durMs) ->
                val displayTitle = savedPath.substringAfterLast('/')
                dao.insertConvertedAudio(
                    ConvertedAudioEntity(title = displayTitle, filePath = savedPath, durationMs = durMs, sizeBytes = 0L, createdAt = System.currentTimeMillis())
                )
                _conversionStatus.value = "Saved $savedPath"
                refreshMedia()
            }.onFailure { err ->
                _conversionStatus.value = "Failed: ${err.message ?: "Unsupported audio codec"}"
            }
            _isConverting.value = false
            _conversionProgress.value = 0f
        }
    }
    fun clearConversionStatus() { _conversionStatus.value = null }

    fun convertedToVideoItem(c: ConvertedAudioEntity): VideoItem {
        val uriStr = if (c.filePath.startsWith("/")) Uri.fromFile(java.io.File(c.filePath)).toString() else c.filePath
        return VideoItem(
            -c.id - 50000L, c.title, uriStr, c.filePath,
            "Music/Play8", "converted", c.durationMs, c.sizeBytes, 0, 0, c.createdAt / 1000L, isAudio = true
        )
    }

    override fun onCleared() {
        equalizer?.release()
        bassBoost?.release()
        presetReverb?.release()
        loudnessEnhancer?.release()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
