package com.play8.videoplayer.ui.viewmodel

import android.app.Application
import android.content.ComponentName
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.play8.videoplayer.Play8App
import com.play8.videoplayer.data.db.BlacklistedFolderEntity
import com.play8.videoplayer.data.db.ConvertedAudioEntity
import com.play8.videoplayer.data.db.CourseEntity
import com.play8.videoplayer.data.db.CourseLectureEntity
import com.play8.videoplayer.data.db.FavoriteEntity
import com.play8.videoplayer.data.db.PlaybackHistoryEntity
import com.play8.videoplayer.data.db.PlaylistEntity
import com.play8.videoplayer.data.db.PlaylistItemEntity
import com.play8.videoplayer.data.db.ReminderEntity
import com.play8.videoplayer.data.db.StreamHistoryEntity
import com.play8.videoplayer.data.db.VaultItemEntity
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class Play8ViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as Play8App
    private val dao = app.database.dao()
    val preferences = app.preferences
    private val repository = app.repository

    private val _rawVideos = MutableStateFlow<List<VideoItem>>(emptyList())
    private val _audioFiles = MutableStateFlow<List<VideoItem>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _sortOption = MutableStateFlow(preferences.getSortOption())
    private val _sortDirection = MutableStateFlow(preferences.getSortDirection())
    private val _isGridMode = MutableStateFlow(preferences.isGridMode())
    private val _isScanning = MutableStateFlow(false)
    private val _subtitleStyle = MutableStateFlow(preferences.getSubtitleStyle())
    private val _vaultUnlocked = MutableStateFlow(false)
    private val _bgAudioScreenOff = MutableStateFlow(preferences.isBgAudioScreenOff())
    private val _resumePolicy = MutableStateFlow(preferences.getResumePolicy())

    // Gesture sensitivity
    private val _seekSens = MutableStateFlow(preferences.getSeekSensitivity())
    private val _volSens = MutableStateFlow(preferences.getVolSensitivity())
    private val _brightSens = MutableStateFlow(preferences.getBrightSensitivity())

    // 60/30/10 Theme & custom background
    private val _themePalette = MutableStateFlow(preferences.getThemePalette())
    private val _bgImageUri = MutableStateFlow(preferences.getBgImageUri())
    private val _bgDimAlpha = MutableStateFlow(preferences.getBgDimAlpha())

    // Playback queue & state (Speed ALWAYS starts at 1.0×!)
    private val _queue = MutableStateFlow<List<VideoItem>>(emptyList())
    private val _currentIndex = MutableStateFlow(0)
    private val _isPlaying = MutableStateFlow(false)
    private val _positionMs = MutableStateFlow(0L)
    private val _durationMs = MutableStateFlow(0L)
    private val _playMode = MutableStateFlow(PlayMode.SERIAL)
    private val _playbackSpeed = MutableStateFlow(1.0f)
    private val _controllerFlow = MutableStateFlow<MediaController?>(null)

    // Resume confirmation dialog state
    private val _pendingResumeMs = MutableStateFlow<Long?>(null)
    // A-B Repeat
    private val _abStartMs = MutableStateFlow<Long?>(null)
    private val _abEndMs = MutableStateFlow<Long?>(null)
    // Sleep timer
    private val _sleepRemainingMin = MutableStateFlow(0)
    private var sleepJob: Job? = null
    // Equalizer
    private val _bassStrength = MutableStateFlow(0)
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null

    private val _conversionStatus = MutableStateFlow<String?>(null)
    private val _pendingVaultDeleteUri = MutableStateFlow<Uri?>(null)

    private var controllerFuture: ListenableFuture<MediaController>? = null

    val searchQuery = _searchQuery.asStateFlow()
    val sortOption = _sortOption.asStateFlow()
    val sortDirection = _sortDirection.asStateFlow()
    val isGridMode = _isGridMode.asStateFlow()
    val isScanning = _isScanning.asStateFlow()
    val subtitleStyle = _subtitleStyle.asStateFlow()
    val vaultUnlocked = _vaultUnlocked.asStateFlow()
    val bgAudioScreenOff = _bgAudioScreenOff.asStateFlow()
    val resumePolicy = _resumePolicy.asStateFlow()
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
    val controllerFlow = _controllerFlow.asStateFlow()
    val pendingResumeMs = _pendingResumeMs.asStateFlow()
    val abStartMs = _abStartMs.asStateFlow()
    val abEndMs = _abEndMs.asStateFlow()
    val sleepRemainingMin = _sleepRemainingMin.asStateFlow()
    val bassStrength = _bassStrength.asStateFlow()
    val conversionStatus = _conversionStatus.asStateFlow()
    val pendingVaultDeleteUri = _pendingVaultDeleteUri.asStateFlow()

    val currentVideo: StateFlow<VideoItem?> = combine(_queue, _currentIndex) { q, i ->
        q.getOrNull(i)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val blacklist = dao.observeBlacklist().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val history = dao.observeHistory().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val favorites = dao.observeFavorites().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val playlists = dao.observePlaylists().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val playlistItems = dao.observeAllPlaylistItems().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val vaultItems = dao.observeVaultItems().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val streamHistory = dao.observeStreamHistory().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val courses = dao.observeCourses().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allLectures = dao.observeAllLectures().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val convertedAudio = dao.observeConvertedAudio().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val reminders = dao.observeReminders().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val videos: StateFlow<List<VideoItem>> = combine(
        _rawVideos, blacklist, _searchQuery, _sortOption, _sortDirection
    ) { list, bl, q, opt, dir ->
        val blocked = bl.map { it.folderPath }.toSet()
        val visible = list.filter { it.folderPath !in blocked }.filter {
            q.isBlank() || it.title.contains(q, true) || it.folderName.contains(q, true)
        }
        val sorted = when (opt) {
            SortOption.DATE -> visible.sortedBy { it.dateAddedSec }
            SortOption.SIZE -> visible.sortedBy { it.sizeBytes }
            SortOption.NAME -> visible.sortedBy { it.title.lowercase() }
            SortOption.LENGTH -> visible.sortedBy { it.durationMs }
        }
        if (dir == SortDirection.DESC) sorted.reversed() else sorted
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val folders: StateFlow<List<VideoFolder>> = combine(_rawVideos, blacklist, _searchQuery) { list, bl, q ->
        val blocked = bl.map { it.folderPath }.toSet()
        val visible = list.filter { it.folderPath !in blocked }.filter {
            q.isBlank() || it.title.contains(q, true) || it.folderName.contains(q, true)
        }
        repository.groupByFolders(visible)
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
                        if (idx in _queue.value.indices) _currentIndex.value = idx
                        // Always reset speed to 1.0x for each video!
                        _playbackSpeed.value = 1.0f
                        mc.setPlaybackSpeed(1.0f)
                        _abStartMs.value = null
                        _abEndMs.value = null
                    }
                    override fun onPlaybackStateChanged(state: Int) {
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
        }
    }

    private fun startPoller() {
        viewModelScope.launch {
            var tick = 0
            while (true) {
                val mc = _controllerFlow.value
                if (mc != null) {
                    val pos = mc.currentPosition.coerceAtLeast(0L)
                    val dur = mc.duration.coerceAtLeast(currentVideo.value?.durationMs ?: 0L)
                    _positionMs.value = pos
                    _durationMs.value = dur

                    val a = _abStartMs.value
                    val b = _abEndMs.value
                    if (a != null && b != null && b > a && pos >= b && mc.isPlaying) {
                        mc.seekTo(a)
                    }

                    tick++
                    if (tick % 8 == 0 && mc.isPlaying) {
                        currentVideo.value?.let { v ->
                            saveHistory(v.uriString, v.title, pos, dur, v.isNetworkStream)
                        }
                    }
                }
                delay(400L)
            }
        }
    }

    fun playQueue(items: List<VideoItem>, startIndex: Int = 0, startAtMs: Long? = null) {
        if (items.isEmpty()) return
        val safeIdx = startIndex.coerceIn(0, items.lastIndex)
        _queue.value = items
        _currentIndex.value = safeIdx
        _playbackSpeed.value = 1.0f // Always start at 1.0x!
        _abStartMs.value = null
        _abEndMs.value = null

        viewModelScope.launch {
            val target = items[safeIdx]
            val saved = if (target.isNetworkStream || startAtMs != null) 0L else (dao.getHistory(target.uriString)?.positionMs ?: 0L)
            val mc = _controllerFlow.value ?: return@launch
            mc.setMediaItems(items.map { buildMediaItem(it) }, safeIdx, startAtMs ?: 0L)
            mc.setPlaybackSpeed(1.0f)
            applyPlayModeToController(mc, _playMode.value)
            mc.prepare()

            if (startAtMs == null && saved > 3000L && !target.isNetworkStream && saved < target.durationMs - 2000L) {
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

    private fun buildMediaItem(v: VideoItem): MediaItem {
        val b = MediaItem.Builder()
            .setMediaId(v.uriString)
            .setUri(v.uriString)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(v.title).setArtist(v.folderName).build())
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
    }

    // Single cycling PlayMode icon: Serial -> Shuffle -> Loop One -> Serial
    fun cyclePlayMode() {
        val next = when (_playMode.value) {
            PlayMode.SERIAL -> PlayMode.SHUFFLE
            PlayMode.SHUFFLE -> PlayMode.LOOP_ONE
            PlayMode.LOOP_ONE -> PlayMode.SERIAL
        }
        _playMode.value = next
        _controllerFlow.value?.let { applyPlayModeToController(it, next) }
    }

    private fun applyPlayModeToController(mc: MediaController, mode: PlayMode) {
        when (mode) {
            PlayMode.SERIAL -> { mc.shuffleModeEnabled = false; mc.repeatMode = Player.REPEAT_MODE_ALL }
            PlayMode.SHUFFLE -> { mc.shuffleModeEnabled = true; mc.repeatMode = Player.REPEAT_MODE_ALL }
            PlayMode.LOOP_ONE -> { mc.shuffleModeEnabled = false; mc.repeatMode = Player.REPEAT_MODE_ONE }
        }
    }

    fun togglePlayPause() { _controllerFlow.value?.let { if (it.isPlaying) it.pause() else it.play() } }
    fun seekTo(ms: Long) { _controllerFlow.value?.seekTo(ms.coerceAtLeast(0L)); _positionMs.value = ms.coerceAtLeast(0L) }
    fun skipBy(deltaMs: Long) {
        val mc = _controllerFlow.value ?: return
        val d = mc.duration.coerceAtLeast(0L)
        val target = (mc.currentPosition + deltaMs).coerceIn(0L, if (d > 0L) d else Long.MAX_VALUE)
        mc.seekTo(target)
        _positionMs.value = target
    }
    fun playNext() { _controllerFlow.value?.let { if (it.hasNextMediaItem()) it.seekToNextMediaItem() } }
    fun playPrevious() { _controllerFlow.value?.let { if (it.hasPreviousMediaItem()) it.seekToPreviousMediaItem() else it.seekTo(0L) } }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = ((speed * 20).toInt() / 20f).coerceIn(0.25f, 4.0f)
        _playbackSpeed.value = clamped
        _controllerFlow.value?.setPlaybackSpeed(clamped)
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

    fun setBassStrength(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        _bassStrength.value = clamped
        runCatching { bassBoost?.setStrength(clamped.toShort()) }
    }

    fun refreshMedia() {
        viewModelScope.launch {
            _isScanning.value = true
            _rawVideos.value = repository.scanVideos()
            _audioFiles.value = repository.scanAudio()
            _isScanning.value = false
        }
    }

    fun setSearchQuery(q: String) { _searchQuery.value = q }
    fun setSortOption(o: SortOption) { _sortOption.value = o; preferences.setSortOption(o) }
    fun toggleSortDirection() {
        val next = if (_sortDirection.value == SortDirection.DESC) SortDirection.ASC else SortDirection.DESC
        _sortDirection.value = next
        preferences.setSortDirection(next)
    }
    fun toggleGridMode() { val n = !_isGridMode.value; _isGridMode.value = n; preferences.setGridMode(n) }
    fun setBgAudioScreenOff(v: Boolean) { _bgAudioScreenOff.value = v; preferences.setBgAudioScreenOff(v) }
    fun setResumePolicy(p: ResumePolicy) { _resumePolicy.value = p; preferences.setResumePolicy(p) }
    fun setSeekSensitivity(v: Float) { _seekSens.value = v; preferences.setSeekSensitivity(v) }
    fun setVolSensitivity(v: Float) { _volSens.value = v; preferences.setVolSensitivity(v) }
    fun setBrightSensitivity(v: Float) { _brightSens.value = v; preferences.setBrightSensitivity(v) }
    fun updateSubtitleStyle(s: SubtitleStyle) { _subtitleStyle.value = s; preferences.setSubtitleStyle(s) }

    // 60/30/10 Theme Studio
    fun setThemePalette(p: ThemePalette) { _themePalette.value = p; preferences.setThemePalette(p) }
    fun generateSmartTheme(lock60: Boolean, lock30: Boolean, lock10: Boolean) {
        val next = ThemeGenerator.generate(_themePalette.value, lock60, lock30, lock10)
        setThemePalette(next)
    }
    fun setBgImageUri(uri: String?) { _bgImageUri.value = uri; preferences.setBgImageUri(uri) }
    fun setBgDimAlpha(a: Float) { _bgDimAlpha.value = a; preferences.setBgDimAlpha(a) }

    fun pauseIfNotBgAllowed() {
        if (!_bgAudioScreenOff.value && currentVideo.value?.isAudio != true) {
            _controllerFlow.value?.pause()
        }
    }

    // History / Favorites / Playlists
    fun saveHistory(uri: String, title: String, pos: Long, dur: Long, isStream: Boolean) {
        if (dur <= 0L && !isStream) return
        viewModelScope.launch { dao.upsertHistory(PlaybackHistoryEntity(uri, title, pos, dur, System.currentTimeMillis(), isStream)) }
    }
    fun clearHistory() { viewModelScope.launch { dao.clearHistory() } }

    fun toggleFavorite(v: VideoItem, isFav: Boolean) {
        viewModelScope.launch {
            if (isFav) dao.removeFavorite(v.uriString)
            else dao.addFavorite(FavoriteEntity(v.uriString, v.title, v.durationMs, v.sizeBytes, v.folderName, System.currentTimeMillis()))
        }
    }
    fun createPlaylist(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { dao.insertPlaylist(PlaylistEntity(name = name.trim(), createdAt = System.currentTimeMillis())) }
    }
    fun renamePlaylist(id: Long, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch { dao.renamePlaylist(id, newName.trim()) }
    }
    fun deletePlaylist(p: PlaylistEntity) { viewModelScope.launch { dao.deletePlaylist(p) } }
    fun addToPlaylist(playlistId: Long, v: VideoItem) {
        viewModelScope.launch { dao.addToPlaylist(PlaylistItemEntity(playlistId, v.uriString, v.title, v.durationMs, System.currentTimeMillis())) }
    }
    fun removeFromPlaylist(playlistId: Long, uri: String) {
        viewModelScope.launch { dao.removeFromPlaylist(playlistId, uri) }
    }

    // Folder Blacklist
    fun hideFolder(folder: VideoFolder) { viewModelScope.launch { dao.blacklistFolder(BlacklistedFolderEntity(folder.path, folder.name)) } }
    fun unhideFolder(path: String) { viewModelScope.launch { dao.unblacklistFolder(path) } }

    // True Vault Move
    fun moveToVault(video: VideoItem) {
        viewModelScope.launch {
            val (copied, needsDeleteUri) = repository.moveVideoToVault(video)
            if (copied && needsDeleteUri != null) {
                _pendingVaultDeleteUri.value = needsDeleteUri
            }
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

    // Courses (fixed duration OR custom timestamps)
    fun createFixedCourse(video: VideoItem, courseTitle: String, lectureMinutes: Int) {
        if (lectureMinutes <= 0 || video.durationMs <= 0L) return
        viewModelScope.launch {
            val courseId = dao.insertCourse(
                CourseEntity(title = courseTitle.ifBlank { video.title }, sourceUri = video.uriString, sourceTitle = video.title, totalDurationMs = video.durationMs, createdAt = System.currentTimeMillis())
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
        }
    }

    fun createCustomCourse(video: VideoItem, courseTitle: String, chapters: List<Triple<String, Long, Long>>) {
        if (chapters.isEmpty()) return
        viewModelScope.launch {
            val courseId = dao.insertCourse(
                CourseEntity(title = courseTitle.ifBlank { video.title }, sourceUri = video.uriString, sourceTitle = video.title, totalDurationMs = video.durationMs, createdAt = System.currentTimeMillis())
            )
            dao.insertLectures(chapters.mapIndexed { idx, (t, s, e) ->
                CourseLectureEntity(courseId = courseId, orderIndex = idx, title = t.ifBlank { "Chapter ${idx + 1}" }, startMs = s, endMs = e)
            })
        }
    }

    fun setLectureCompleted(lectureId: Long, done: Boolean) { viewModelScope.launch { dao.setLectureCompleted(lectureId, done) } }
    fun deleteCourse(c: CourseEntity) { viewModelScope.launch { dao.deleteLecturesForCourse(c.id); dao.deleteCourse(c) } }

    // Reminders / Alarms
    fun scheduleReminder(title: String, note: String, minutesFromNow: Int, isAlarm: Boolean) {
        val triggerMs = System.currentTimeMillis() + minutesFromNow * 60_000L
        viewModelScope.launch {
            val id = dao.insertReminder(ReminderEntity(title = title, note = note, triggerAtMs = triggerMs, isAlarm = isAlarm))
            ReminderScheduler.schedule(app, id.toInt(), title, note, triggerMs, isAlarm)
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
    fun convertVideoToAudio(video: VideoItem) {
        viewModelScope.launch {
            _conversionStatus.value = "Extracting audio from ${video.title}…"
            val res = AudioConverter.extractAudioToM4a(app, video.uriString, video.title)
            res.onSuccess { outFile ->
                dao.insertConvertedAudio(
                    ConvertedAudioEntity(title = outFile.name, filePath = outFile.absolutePath, durationMs = video.durationMs, sizeBytes = outFile.length(), createdAt = System.currentTimeMillis())
                )
                _conversionStatus.value = "Saved ${outFile.name} to Music tab!"
            }.onFailure { err ->
                _conversionStatus.value = "Failed: ${err.message ?: "Unsupported format"}"
            }
        }
    }
    fun clearConversionStatus() { _conversionStatus.value = null }

    fun convertedToVideoItem(c: ConvertedAudioEntity) = VideoItem(
        -c.id - 50000L, c.title, Uri.fromFile(java.io.File(c.filePath)).toString(), c.filePath,
        "Converted Audio", "converted", c.durationMs, c.sizeBytes, 0, 0, c.createdAt / 1000L, isAudio = true
    )

    override fun onCleared() {
        equalizer?.release()
        bassBoost?.release()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
