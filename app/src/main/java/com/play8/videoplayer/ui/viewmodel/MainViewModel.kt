package com.play8.videoplayer.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.play8.videoplayer.Play8App
import com.play8.videoplayer.data.db.FavoriteEntity
import com.play8.videoplayer.data.db.PlaybackHistoryEntity
import com.play8.videoplayer.data.db.PlaylistEntity
import com.play8.videoplayer.data.db.PlaylistItemEntity
import com.play8.videoplayer.data.db.VaultItemEntity
import com.play8.videoplayer.data.model.SortOption
import com.play8.videoplayer.data.model.SubtitleStyle
import com.play8.videoplayer.data.model.VideoFolder
import com.play8.videoplayer.data.model.VideoItem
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
    private val _isScanning = MutableStateFlow(false)
    private val _subtitleStyle = MutableStateFlow(preferences.getSubtitleStyle())
    private val _vaultUnlocked = MutableStateFlow(false)

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()
    val subtitleStyle: StateFlow<SubtitleStyle> = _subtitleStyle.asStateFlow()
    val vaultUnlocked: StateFlow<Boolean> = _vaultUnlocked.asStateFlow()

    val videos: StateFlow<List<VideoItem>> = combine(
        _allVideos, _searchQuery, _sortOption
    ) { list, query, sort ->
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

    fun refreshVideos() {
        viewModelScope.launch {
            _isScanning.value = true
            _allVideos.value = repository.scanDeviceVideos()
            _isScanning.value = false
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
        preferences.setSortOption(option)
    }

    fun updateSubtitleStyle(style: SubtitleStyle) {
        _subtitleStyle.value = style
        preferences.setSubtitleStyle(style)
    }

    fun savePlaybackProgress(uri: String, title: String, positionMs: Long, durationMs: Long, isStream: Boolean) {
        if (durationMs <= 0L && !isStream) return
        viewModelScope.launch {
            dao.upsertHistory(
                PlaybackHistoryEntity(
                    uriString = uri,
                    title = title,
                    positionMs = positionMs.coerceAtLeast(0L),
                    durationMs = durationMs.coerceAtLeast(0L),
                    lastPlayedAt = System.currentTimeMillis(),
                    isNetworkStream = isStream
                )
            )
        }
    }

    suspend fun getSavedPosition(uri: String): Long {
        return dao.getHistory(uri)?.positionMs ?: 0L
    }

    fun toggleFavorite(video: VideoItem, isCurrentlyFavorite: Boolean) {
        viewModelScope.launch {
            if (isCurrentlyFavorite) {
                dao.removeFavorite(video.uriString)
            } else {
                dao.addFavorite(
                    FavoriteEntity(
                        uriString = video.uriString,
                        title = video.title,
                        addedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun createPlaylist(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            dao.insertPlaylist(
                PlaylistEntity(name = name.trim(), createdAt = System.currentTimeMillis())
            )
        }
    }

    fun deletePlaylist(playlist: PlaylistEntity) {
        viewModelScope.launch { dao.deletePlaylist(playlist) }
    }

    fun addVideoToPlaylist(playlistId: Long, video: VideoItem) {
        viewModelScope.launch {
            dao.addToPlaylist(
                PlaylistItemEntity(
                    playlistId = playlistId,
                    uriString = video.uriString,
                    title = video.title,
                    addedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun moveVideoToVault(video: VideoItem, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val ok = repository.importToVault(video)
            onComplete(ok)
        }
    }

    fun deleteVaultItem(item: VaultItemEntity) {
        viewModelScope.launch { repository.deleteFromVault(item) }
    }

    fun unlockVault() {
        _vaultUnlocked.value = true
    }

    fun lockVault() {
        _vaultUnlocked.value = false
    }

    fun buildNetworkVideoItem(url: String): VideoItem {
        val clean = url.trim()
        val guessedTitle = Uri.parse(clean).lastPathSegment?.takeIf { it.isNotBlank() } ?: "Network Stream"
        return VideoItem(
            id = clean.hashCode().toLong(),
            title = guessedTitle,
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
}
