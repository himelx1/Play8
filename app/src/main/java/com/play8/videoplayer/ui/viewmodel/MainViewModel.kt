package com.play8.videoplayer.ui.viewmodel

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.play8.videoplayer.Play8App
import com.play8.videoplayer.data.db.FavoriteEntity
import com.play8.videoplayer.data.db.PlaybackHistoryEntity
import com.play8.videoplayer.data.db.PlaylistEntity
import com.play8.videoplayer.data.db.PlaylistItemEntity
import com.play8.videoplayer.data.db.StreamHistoryEntity
import com.play8.videoplayer.data.db.VaultItemEntity
import com.play8.videoplayer.data.model.LoopMode
import com.play8.videoplayer.data.model.SortOption
import com.play8.videoplayer.data.model.SubtitleStyle
import com.play8.videoplayer.data.model.VideoFolder
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.playback.Play8PlaybackService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as Play8App
    private val dao = app.database.dao()
    val preferences = app.preferences
    private val repository = app.repository

    private val _allVideos = MutableStateFlow<List<VideoItem>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _sortOption = MutableStateFlow(preferences.getSortOption())
    private val _isGridMode = MutableStateFlow(preferences.isGridMode())
    private val _isScanning = MutableStateFlow(false)
    private val _subtitleStyle = MutableStateFlow(preferences.getSubtitleStyle())
    private val _vaultUnlocked = MutableStateFlow(false)
    private val _autoPlayNext = MutableStateFlow(preferences.isAutoPlayNext())
    private val _bgAudioScreenOff = MutableStateFlow(preferences.isBgAudioWhenScreenOff())
    private val _defaultSpeed = MutableStateFlow(preferences.getDefaultSpeed())

    // Queue & Playback state backed by REAL Media3 MediaSessionService!
    private val _queue = MutableStateFlow<List<VideoItem>>(emptyList())
    private val _currentIndex = MutableStateFlow(0)
    private val _isPlaying = MutableStateFlow(false)
    private val _isAudioOnlyActive = MutableStateFlow(false)
    private val _positionMs = MutableStateFlow(0L)
    private val _durationMs = MutableStateFlow(0L)
    private val _shuffleEnabled = MutableStateFlow(false)
    private val _loopMode = MutableStateFlow(LoopMode.OFF)
    private val _playbackSpeed = MutableStateFlow(preferences.getDefaultSpeed())
    private val _controllerFlow = MutableStateFlow<MediaController?>(null)

    private var controllerFuture: ListenableFuture<MediaController>? = null

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()
    val isGridMode: StateFlow<Boolean> = _isGridMode.asStateFlow()
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()
    val subtitleStyle: StateFlow<SubtitleStyle> = _subtitleStyle.asStateFlow()
    val vaultUnlocked: StateFlow<Boolean> = _vaultUnlocked.asStateFlow()
    val autoPlayNext: StateFlow<Boolean> = _autoPlayNext.asStateFlow()
    val bgAudioScreenOff: StateFlow<Boolean> = _bgAudioScreenOff.asStateFlow()
    val defaultSpeed: StateFlow<Float> = _defaultSpeed.asStateFlow()

    val queue: StateFlow<List<VideoItem>> = _queue.asStateFlow()
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()
    val isAudioOnlyActive: StateFlow<Boolean> = _isAudioOnlyActive.asStateFlow()
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()
    val shuffleEnabled: StateFlow<Boolean> = _shuffleEnabled.asStateFlow()
    val loopMode: StateFlow<LoopMode> = _loopMode.asStateFlow()
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()
    val controllerFlow: StateFlow<MediaController?> = _controllerFlow.asStateFlow()

    val currentVideo: StateFlow<VideoItem?> = combine(_queue, _currentIndex) { q, i ->
        q.getOrNull(i)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val videos: StateFlow<List<VideoItem>> = combine(_allVideos, _searchQuery, _sortOption) { list, query, sort ->
        val filtered = if (query.isBlank()) list else {
            list.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.folderName.contains(query, ignoreCase = true)
            }
        }
        when (sort) {
            SortOption.DATE_DESC -> filtered.sortedByDescending { it.dateAddedSec }
            SortOption.NAME_ASC -> filtered.sortedBy { it.title.lowercase() }
            SortOption.DURATION_DESC -> filtered.sortedByDescending { it.durationMs }
            SortOption.SIZE_DESC -> filtered.sortedByDescending { it.sizeBytes }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val folders: StateFlow<List<VideoFolder>> = combine(_allVideos, _searchQuery) { list, query ->
        val filtered = if (query.isBlank()) list else {
            list.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.folderName.contains(query, ignoreCase = true)
            }
        }
        repository.groupByFolders(filtered)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val history: StateFlow<List<PlaybackHistoryEntity>> = dao.observeHistory()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val favorites: StateFlow<List<FavoriteEntity>> = dao.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val playlists: StateFlow<List<PlaylistEntity>> = dao.observePlaylists()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val playlistItems: StateFlow<List<PlaylistItemEntity>> = dao.observeAllPlaylistItems()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val vaultItems: StateFlow<List<VaultItemEntity>> = dao.observeVaultItems()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val streamHistory: StateFlow<List<StreamHistoryEntity>> = dao.observeStreamHistory()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        connectMediaController()
        startPositionPoller()
    }

    private fun connectMediaController() {
        val token = SessionToken(app, ComponentName(app, Play8PlaybackService::class.java))
        val future = MediaController.Builder(app, token).buildAsync()
        controllerFuture = future
        future.addListener({
            runCatching {
                val mc = future.get()
                mc.addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(playing: Boolean) {
                        _isPlaying.value = playing
                    }

                    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                        val idx = mc.currentMediaItemIndex
                        if (idx in _queue.value.indices) {
                            _currentIndex.value = idx
                        }
                    }

                    override fun onPlaybackStateChanged(state: Int) {
                        _durationMs.value = mc.duration.coerceAtLeast(0L)
                    }
                })
                _controllerFlow.value = mc
            }
        }, MoreExecutors.directExecutor())
    }

    private fun startPositionPoller() {
        viewModelScope.launch {
            var tick = 0
            while (true) {
                val mc = _controllerFlow.value
                if (mc != null) {
                    val pos = mc.currentPosition.coerceAtLeast(0L)
                    val dur = mc.duration.coerceAtLeast(currentVideo.value?.durationMs ?: 0L)
                    _positionMs.value = pos
                    _durationMs.value = dur
                    tick++
                    if (tick % 8 == 0 && mc.isPlaying) {
                        currentVideo.value?.let { v ->
                            savePlaybackProgress(v.uriString, v.title, pos, dur, v.isNetworkStream)
                        }
                    }
                }
                delay(400L)
            }
        }
    }

    fun playQueue(
        items: List<VideoItem>,
        startIndex: Int = 0,
        shuffleStart: Boolean = false,
        audioOnly: Boolean = false
    ) {
        if (items.isEmpty()) return
        val ordered = if (shuffleStart) items.shuffled() else items
        val safeIdx = startIndex.coerceIn(0, ordered.lastIndex)
        _queue.value = ordered
        _currentIndex.value = safeIdx
        _isAudioOnlyActive.value = audioOnly
        _shuffleEnabled.value = shuffleStart

        viewModelScope.launch {
            val target = ordered[safeIdx]
            val resumePos = if (target.isNetworkStream) 0L else getSavedPosition(target.uriString)
            val mc = _controllerFlow.value ?: return@launch

            val mediaItems = ordered.map { buildMediaItem(it) }
            mc.setMediaItems(mediaItems, safeIdx, if (resumePos > 2000L) resumePos else 0L)
            mc.shuffleModeEnabled = shuffleStart
            mc.repeatMode = when (_loopMode.value) {
                LoopMode.OFF -> Player.REPEAT_MODE_OFF
                LoopMode.ALL -> Player.REPEAT_MODE_ALL
                LoopMode.ONE -> Player.REPEAT_MODE_ONE
            }
            mc.setPlaybackSpeed(_playbackSpeed.value)
            mc.prepare()
            mc.play()
        }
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

    private fun buildMediaItem(video: VideoItem): MediaItem {
        val builder = MediaItem.Builder()
            .setMediaId(video.uriString)
            .setUri(video.uriString)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(video.title)
                    .setArtist(video.folderName)
                    .build()
            )
        video.subtitleUriString?.let { subStr ->
            val mime = when {
                subStr.endsWith(".vtt", true) -> MimeTypes.TEXT_VTT
                subStr.endsWith(".ass", true) || subStr.endsWith(".ssa", true) -> MimeTypes.TEXT_SSA
                else -> MimeTypes.APPLICATION_SUBRIP
            }
            builder.setSubtitleConfigurations(
                listOf(
                    MediaItem.SubtitleConfiguration.Builder(Uri.parse(subStr))
                        .setMimeType(mime)
                        .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                        .build()
                )
            )
        }
        return builder.build()
    }

    fun togglePlayPause() {
        val mc = _controllerFlow.value ?: return
        if (mc.isPlaying) mc.pause() else mc.play()
    }

    fun seekTo(ms: Long) {
        val mc = _controllerFlow.value ?: return
        mc.seekTo(ms.coerceAtLeast(0L))
        _positionMs.value = ms.coerceAtLeast(0L)
    }

    fun skipBy(deltaMs: Long) {
        val mc = _controllerFlow.value ?: return
        val maxDur = mc.duration.coerceAtLeast(0L)
        val target = (mc.currentPosition + deltaMs).coerceIn(0L, if (maxDur > 0L) maxDur else Long.MAX_VALUE)
        mc.seekTo(target)
        _positionMs.value = target
    }

    fun playNext() {
        val mc = _controllerFlow.value ?: return
        if (mc.hasNextMediaItem()) mc.seekToNextMediaItem()
    }

    fun playPrevious() {
        val mc = _controllerFlow.value ?: return
        if (mc.hasPreviousMediaItem()) mc.seekToPreviousMediaItem() else mc.seekTo(0L)
    }

    fun toggleShuffle() {
        val next = !_shuffleEnabled.value
        _shuffleEnabled.value = next
        _controllerFlow.value?.shuffleModeEnabled = next
    }

    fun cycleLoopMode() {
        val next = when (_loopMode.value) {
            LoopMode.OFF -> LoopMode.ALL
            LoopMode.ALL -> LoopMode.ONE
            LoopMode.ONE -> LoopMode.OFF
        }
        _loopMode.value = next
        _controllerFlow.value?.repeatMode = when (next) {
            LoopMode.OFF -> Player.REPEAT_MODE_OFF
            LoopMode.ALL -> Player.REPEAT_MODE_ALL
            LoopMode.ONE -> Player.REPEAT_MODE_ONE
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
        _controllerFlow.value?.setPlaybackSpeed(speed)
    }

    fun setAudioOnlyMode(audioOnly: Boolean) {
        _isAudioOnlyActive.value = audioOnly
    }

    fun stopIfNotBackgroundAllowed() {
        if (!_bgAudioScreenOff.value && !_isAudioOnlyActive.value) {
            _controllerFlow.value?.pause()
        }
    }

    fun refreshVideos() {
        viewModelScope.launch {
            _isScanning.value = true
            _allVideos.value = repository.scanDeviceVideos()
            _isScanning.value = false
        }
    }

    fun setSearchQuery(q: String) { _searchQuery.value = q }
    fun setSortOption(o: SortOption) { _sortOption.value = o; preferences.setSortOption(o) }
    fun toggleGridMode() {
        val next = !_isGridMode.value
        _isGridMode.value = next
        preferences.setGridMode(next)
    }
    fun setAutoPlayNext(v: Boolean) { _autoPlayNext.value = v; preferences.setAutoPlayNext(v) }
    fun setBgAudioScreenOff(v: Boolean) { _bgAudioScreenOff.value = v; preferences.setBgAudioWhenScreenOff(v) }
    fun setDefaultSpeed(s: Float) { _defaultSpeed.value = s; preferences.setDefaultSpeed(s); setPlaybackSpeed(s) }
    fun updateSubtitleStyle(style: SubtitleStyle) { _subtitleStyle.value = style; preferences.setSubtitleStyle(style) }

    fun savePlaybackProgress(uri: String, title: String, positionMs: Long, durationMs: Long, isStream: Boolean) {
        if (durationMs <= 0L && !isStream) return
        viewModelScope.launch {
            dao.upsertHistory(
                PlaybackHistoryEntity(uri, title, positionMs.coerceAtLeast(0L), durationMs.coerceAtLeast(0L), System.currentTimeMillis(), isStream)
            )
        }
    }

    fun clearHistory() { viewModelScope.launch { dao.clearHistory() } }
    suspend fun getSavedPosition(uri: String): Long = dao.getHistory(uri)?.positionMs ?: 0L

    fun toggleFavorite(video: VideoItem, isFav: Boolean) {
        viewModelScope.launch {
            if (isFav) dao.removeFavorite(video.uriString)
            else dao.addFavorite(FavoriteEntity(video.uriString, video.title, System.currentTimeMillis()))
        }
    }

    fun createPlaylist(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { dao.insertPlaylist(PlaylistEntity(name = name.trim(), createdAt = System.currentTimeMillis())) }
    }

    fun deletePlaylist(p: PlaylistEntity) { viewModelScope.launch { dao.deletePlaylist(p) } }

    fun addVideoToPlaylist(playlistId: Long, video: VideoItem) {
        viewModelScope.launch {
            dao.addToPlaylist(PlaylistItemEntity(playlistId, video.uriString, video.title, System.currentTimeMillis()))
        }
    }

    fun removeFromPlaylist(playlistId: Long, uri: String) {
        viewModelScope.launch { dao.removeFromPlaylist(playlistId, uri) }
    }

    fun moveVideoToVault(video: VideoItem) { viewModelScope.launch { repository.importToVault(video) } }
    fun deleteVaultItem(item: VaultItemEntity) { viewModelScope.launch { repository.deleteFromVault(item) } }
    fun unlockVault() { _vaultUnlocked.value = true }
    fun lockVault() { _vaultUnlocked.value = false }

    fun saveAndPlayStream(url: String): VideoItem {
        val clean = url.trim()
        val label = Uri.parse(clean).lastPathSegment?.takeIf { it.isNotBlank() } ?: "Network Stream"
        viewModelScope.launch {
            dao.insertStreamHistory(StreamHistoryEntity(clean, label, System.currentTimeMillis()))
        }
        return VideoItem(
            id = clean.hashCode().toLong(),
            title = label,
            uriString = clean,
            path = clean,
            folderName = "Stream",
            folderPath = "stream",
            durationMs = 0L,
            sizeBytes = 0L,
            width = 0,
            height = 0,
            dateAddedSec = System.currentTimeMillis() / 1000L,
            isNetworkStream = true
        )
    }

    fun deleteStreamHistory(url: String) {
        viewModelScope.launch { dao.deleteStreamHistory(url) }
    }

    fun vaultEntityToVideoItem(entity: VaultItemEntity): VideoItem {
        return VideoItem(
            id = entity.id,
            title = entity.title,
            uriString = Uri.fromFile(java.io.File(entity.privateFilePath)).toString(),
            path = entity.privateFilePath,
            folderName = "Private Vault",
            folderPath = "vault",
            durationMs = entity.durationMs,
            sizeBytes = entity.sizeBytes,
            width = 0,
            height = 0,
            dateAddedSec = entity.addedAt / 1000L,
            isVaultItem = true
        )
    }

    override fun onCleared() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
