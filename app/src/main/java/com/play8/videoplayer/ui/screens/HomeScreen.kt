package com.play8.videoplayer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.play8.videoplayer.data.db.PlaybackHistoryEntity
import com.play8.videoplayer.data.db.PlaylistEntity
import com.play8.videoplayer.data.model.SortOption
import com.play8.videoplayer.data.model.VideoFolder
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.data.model.formatFileSize
import com.play8.videoplayer.ui.components.DarkCard
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.FloatingGlassNavBar
import com.play8.videoplayer.ui.components.FloatingTabItem
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.GreenActionPill
import com.play8.videoplayer.ui.components.MiniNowPlayingBar
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.components.VideoSkeletonRow
import com.play8.videoplayer.ui.theme.Play8Black
import com.play8.videoplayer.ui.theme.Play8Green
import com.play8.videoplayer.ui.theme.Play8GreenDeep
import com.play8.videoplayer.ui.theme.Play8Surface
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.MainViewModel

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    hasStoragePermission: Boolean,
    onRequestPermission: () -> Unit,
    onPlayQueue: (List<VideoItem>, Int, Boolean) -> Unit,
    onOpenAudio: () -> Unit,
    onOpenFolder: (VideoFolder) -> Unit,
    onOpenPlaylist: (PlaylistEntity) -> Unit,
    onOpenStreamPage: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val videos by viewModel.videos.collectAsState()
    val folders by viewModel.folders.collectAsState()
    val history by viewModel.history.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val playlistItems by viewModel.playlistItems.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    val isGridMode by viewModel.isGridMode.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val currentVideo by viewModel.currentVideo.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()

    var currentTab by remember { mutableIntStateOf(0) }
    var searchVisible by remember { mutableStateOf(false) }
    var playlistPickerVideo by remember { mutableStateOf<VideoItem?>(null) }

    val favoriteUris = remember(favorites) { favorites.map { it.uriString }.toSet() }
    val tabs = remember {
        listOf(
            FloatingTabItem(0, "Videos", Play8Icons.VideoLib),
            FloatingTabItem(1, "Folders", Play8Icons.Folder),
            FloatingTabItem(2, "Library", Play8Icons.Playlist),
            FloatingTabItem(3, "Vault", Icons.Default.Lock)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Play8Black)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Crisp Top Header (never overlaps status bar!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when (currentTab) {
                        1 -> "Folders"
                        2 -> "Library"
                        3 -> "Vault"
                        else -> "Play8"
                    },
                    color = Play8TextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.8).sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassCircleButton(
                        icon = Play8Icons.Link,
                        contentDescription = "Network Stream",
                        onClick = onOpenStreamPage,
                        size = 38.dp
                    )
                    GlassCircleButton(
                        icon = if (searchVisible) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = "Search",
                        active = searchVisible,
                        onClick = {
                            searchVisible = !searchVisible
                            if (!searchVisible) viewModel.setSearchQuery("")
                        },
                        size = 38.dp
                    )
                    GlassCircleButton(
                        icon = Icons.Default.Settings,
                        contentDescription = "Settings",
                        onClick = onOpenSettings,
                        size = 38.dp
                    )
                }
            }

            if (searchVisible) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::setSearchQuery,
                    placeholder = { Text("Search videos or folders…", color = Play8TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Play8Green,
                        unfocusedBorderColor = Color(0x22FFFFFF),
                        focusedTextColor = Play8TextPrimary,
                        unfocusedTextColor = Play8TextPrimary,
                        focusedContainerColor = Play8Surface,
                        unfocusedContainerColor = Play8Surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 10.dp)
                )
            }

            // Tab body
            Box(modifier = Modifier.weight(1f)) {
                when (currentTab) {
                    0 -> {
                        if (!hasStoragePermission) {
                            PermissionCard(onRequestPermission = onRequestPermission)
                        } else {
                            VideosTabContent(
                                videos = videos,
                                history = history,
                                sortOption = sortOption,
                                isGridMode = isGridMode,
                                isScanning = isScanning,
                                favoriteUris = favoriteUris,
                                onSortChange = viewModel::setSortOption,
                                onToggleGrid = viewModel::toggleGridMode,
                                onRefresh = viewModel::refreshVideos,
                                onPlayIndex = { idx -> onPlayQueue(videos, idx, false) },
                                onShuffleAll = { onPlayQueue(videos, 0, true) },
                                onResume = { entry ->
                                    val found = videos.firstOrNull { it.uriString == entry.uriString }
                                    val target = found ?: VideoItem(
                                        id = entry.uriString.hashCode().toLong(),
                                        title = entry.title,
                                        uriString = entry.uriString,
                                        path = "",
                                        folderName = if (entry.isNetworkStream) "Stream" else "Recent",
                                        folderPath = "",
                                        durationMs = entry.durationMs,
                                        sizeBytes = 0L,
                                        width = 0,
                                        height = 0,
                                        dateAddedSec = entry.lastPlayedAt / 1000L,
                                        isNetworkStream = entry.isNetworkStream
                                    )
                                    val idx = videos.indexOfFirst { it.uriString == target.uriString }
                                    if (idx >= 0) onPlayQueue(videos, idx, false)
                                    else onPlayQueue(listOf(target), 0, false)
                                },
                                onToggleFavorite = { v -> viewModel.toggleFavorite(v, v.uriString in favoriteUris) },
                                onAddToPlaylist = { playlistPickerVideo = it },
                                onMoveToVault = { viewModel.moveVideoToVault(it) }
                            )
                        }
                    }

                    1 -> {
                        if (!hasStoragePermission) {
                            PermissionCard(onRequestPermission = onRequestPermission)
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 140.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(folders, key = { it.path }) { folder ->
                                    FolderRow(folder = folder, onClick = { onOpenFolder(folder) })
                                }
                            }
                        }
                    }

                    2 -> {
                        LibraryTabContent(
                            favorites = favorites,
                            playlists = playlists,
                            playlistItems = playlistItems,
                            allVideos = videos,
                            onCreatePlaylist = viewModel::createPlaylist,
                            onDeletePlaylist = viewModel::deletePlaylist,
                            onOpenPlaylist = onOpenPlaylist,
                            onPlayVideo = { v -> onPlayQueue(listOf(v), 0, false) }
                        )
                    }

                    3 -> VaultScreen(
                        viewModel = viewModel,
                        onPlayVideo = { v -> onPlayQueue(listOf(v), 0, false) }
                    )
                }
            }
        }

        // Bottom floating Mini-player + Glassmorphic Pill Nav Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            currentVideo?.let { active ->
                MiniNowPlayingBar(
                    title = active.title,
                    isPlaying = isPlaying,
                    onPlayPause = { viewModel.togglePlayPause() },
                    onOpenAudio = onOpenAudio
                )
            }
            FloatingGlassNavBar(
                tabs = tabs,
                selectedIndex = currentTab,
                onSelect = { currentTab = it }
            )
        }
    }

    playlistPickerVideo?.let { video ->
        AddToPlaylistDialog(
            playlists = playlists,
            onDismiss = { playlistPickerVideo = null },
            onCreate = viewModel::createPlaylist,
            onPick = { pl ->
                viewModel.addVideoToPlaylist(pl.id, video)
                playlistPickerVideo = null
            }
        )
    }
}

@Composable
private fun PermissionCard(onRequestPermission: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        DarkCard(modifier = Modifier.padding(28.dp), cornerRadius = 22.dp) {
            Column(
                modifier = Modifier.padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Play8GreenDeep),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Play8Icons.VideoLib, contentDescription = null, tint = Play8Green, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("Allow Video Access", color = Play8TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Play8 needs permission to load local videos and thumbnails.", color = Play8TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))
                GreenActionPill(text = "Allow Access", onClick = onRequestPermission)
            }
        }
    }
}

@Composable
private fun VideosTabContent(
    videos: List<VideoItem>,
    history: List<PlaybackHistoryEntity>,
    sortOption: SortOption,
    isGridMode: Boolean,
    isScanning: Boolean,
    favoriteUris: Set<String>,
    onSortChange: (SortOption) -> Unit,
    onToggleGrid: () -> Unit,
    onRefresh: () -> Unit,
    onPlayIndex: (Int) -> Unit,
    onShuffleAll: () -> Unit,
    onResume: (PlaybackHistoryEntity) -> Unit,
    onToggleFavorite: (VideoItem) -> Unit,
    onAddToPlaylist: (VideoItem) -> Unit,
    onMoveToVault: (VideoItem) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (history.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Continue Watching", color = Play8TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("${history.size} recent", color = Play8TextSecondary, fontSize = 12.sp)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(history, key = { it.uriString }) { entry ->
                        ContinueWatchingTile(entry = entry, onClick = { onResume(entry) })
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        // Filter pills + Grid/List switch + Shuffle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SortOption.entries) { opt ->
                        FilterPill(
                            text = opt.label,
                            selected = sortOption == opt,
                            onClick = { onSortChange(opt) }
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                GlassCircleButton(
                    icon = if (isGridMode) Play8Icons.ListRows else Play8Icons.Grid,
                    contentDescription = "Switch layout",
                    onClick = onToggleGrid,
                    size = 36.dp,
                    iconSize = 18.dp
                )
            }
            Spacer(Modifier.height(12.dp))
            if (videos.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("All Videos (${videos.size})", color = Play8TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GreenActionPill(text = "Shuffle", icon = Play8Icons.Shuffle, onClick = onShuffleAll)
                        GlassCircleButton(icon = Icons.Default.Refresh, contentDescription = "Refresh", onClick = onRefresh, size = 36.dp, iconSize = 18.dp)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        if (isScanning && videos.isEmpty()) {
            items(6) { VideoSkeletonRow() }
        } else if (videos.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                    Text("No videos found on device.", color = Play8TextSecondary)
                }
            }
        } else if (isGridMode) {
            val chunked = videos.withIndex().chunked(2)
            items(chunked) { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { indexed ->
                        VideoGridTile(
                            video = indexed.value,
                            modifier = Modifier.weight(1f),
                            onPlay = { onPlayIndex(indexed.index) }
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        } else {
            itemsIndexed(videos, key = { _, v -> v.id }) { idx, video ->
                CleanVideoRow(
                    video = video,
                    isFavorite = video.uriString in favoriteUris,
                    onPlay = { onPlayIndex(idx) },
                    onToggleFavorite = { onToggleFavorite(video) },
                    onAddToPlaylist = { onAddToPlaylist(video) },
                    onMoveToVault = { onMoveToVault(video) }
                )
            }
        }
    }
}

@Composable
private fun ContinueWatchingTile(entry: PlaybackHistoryEntity, onClick: () -> Unit) {
    val progress = if (entry.durationMs > 0L) (entry.positionMs.toFloat() / entry.durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    Column(
        modifier = Modifier
            .width(166.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(98.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Play8Surface)
        ) {
            AsyncImage(
                model = entry.uriString,
                contentDescription = entry.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(7.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xC0000000))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(formatDuration(entry.positionMs), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(3.dp),
                color = Play8Green,
                trackColor = Color(0x44FFFFFF)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = entry.title,
            color = Play8TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CleanVideoRow(
    video: VideoItem,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onMoveToVault: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onPlay() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 86.dp, height = 60.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Play8Surface)
        ) {
            AsyncImage(
                model = video.uriString,
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (video.durationMs > 0L) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xC6000000))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(formatDuration(video.durationMs), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = video.title,
                color = Play8TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            val res = if (video.height > 0) "${video.height}p • " else ""
            Text(
                text = "$res${formatFileSize(video.sizeBytes)} • ${video.folderName}",
                color = Play8TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Options",
                tint = Play8TextSecondary,
                modifier = Modifier
                    .size(34.dp)
                    .clickable { menuExpanded = true }
                    .padding(6.dp)
            )
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier.background(Color(0xFF1A1E1C))
            ) {
                DropdownMenuItem(
                    text = { Text(if (isFavorite) "Remove Favorite" else "Add to Favorites", color = Color.White) },
                    leadingIcon = {
                        Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null, tint = Play8Green)
                    },
                    onClick = { menuExpanded = false; onToggleFavorite() }
                )
                DropdownMenuItem(
                    text = { Text("Add to Playlist", color = Color.White) },
                    leadingIcon = { Icon(Play8Icons.Playlist, contentDescription = null, tint = Play8Green) },
                    onClick = { menuExpanded = false; onAddToPlaylist() }
                )
                DropdownMenuItem(
                    text = { Text("Copy to Vault", color = Color.White) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Play8Green) },
                    onClick = { menuExpanded = false; onMoveToVault() }
                )
            }
        }
    }
}

@Composable
private fun VideoGridTile(
    video: VideoItem,
    modifier: Modifier = Modifier,
    onPlay: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onPlay() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Play8Surface)
        ) {
            AsyncImage(
                model = video.uriString,
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (video.durationMs > 0L) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xC6000000))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(formatDuration(video.durationMs), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = video.title,
            color = Play8TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${formatFileSize(video.sizeBytes)} • ${video.folderName}",
            color = Play8TextSecondary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FolderRow(folder: VideoFolder, onClick: () -> Unit) {
    DarkCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Play8GreenDeep),
                contentAlignment = Alignment.Center
            ) {
                Icon(Play8Icons.Folder, contentDescription = null, tint = Play8Green, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(folder.name, color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("${folder.count} videos • ${formatFileSize(folder.totalSizeBytes)}", color = Play8TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun LibraryTabContent(
    favorites: List<com.play8.videoplayer.data.db.FavoriteEntity>,
    playlists: List<PlaylistEntity>,
    playlistItems: List<com.play8.videoplayer.data.db.PlaylistItemEntity>,
    allVideos: List<VideoItem>,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (PlaylistEntity) -> Unit,
    onOpenPlaylist: (PlaylistEntity) -> Unit,
    onPlayVideo: (VideoItem) -> Unit
) {
    var createDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Playlists", color = Play8TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                GreenActionPill(text = "New", icon = Icons.Default.Add, onClick = { createDialog = true })
            }
        }

        items(playlists, key = { it.id }) { pl ->
            val count = playlistItems.count { it.playlistId == pl.id }
            DarkCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, onClick = { onOpenPlaylist(pl) }) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Play8GreenDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Play8Icons.Playlist, contentDescription = null, tint = Play8Green)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(pl.name, color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("$count item(s)", color = Play8TextSecondary, fontSize = 12.sp)
                        }
                    }
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Play8TextSecondary,
                        modifier = Modifier.clickable { onDeletePlaylist(pl) }.padding(6.dp)
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Favorites (${favorites.size})", color = Play8TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }

        items(favorites, key = { it.uriString }) { fav ->
            val match = allVideos.firstOrNull { it.uriString == fav.uriString }
            DarkCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onPlayVideo(
                        match ?: VideoItem(
                            fav.uriString.hashCode().toLong(), fav.title, fav.uriString, "",
                            "Favorites", "", 0L, 0L, 0, 0, fav.addedAt / 1000L
                        )
                    )
                }
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Play8Green)
                    Spacer(Modifier.width(12.dp))
                    Text(fav.title, color = Play8TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }

    if (createDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { createDialog = false },
            containerColor = Color(0xFF141816),
            title = { Text("New Playlist", color = Color.White) },
            text = {
                OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Name") }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = { onCreatePlaylist(name); createDialog = false }) {
                    Text("Create", color = Play8Green)
                }
            },
            dismissButton = {
                TextButton(onClick = { createDialog = false }) { Text("Cancel", color = Play8TextSecondary) }
            }
        )
    }
}

@Composable
private fun AddToPlaylistDialog(
    playlists: List<PlaylistEntity>,
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
    onPick: (PlaylistEntity) -> Unit
) {
    var newName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF141816),
        title = { Text("Add to Playlist", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                playlists.forEach { pl ->
                    FilterPill(text = pl.name, selected = false, modifier = Modifier.fillMaxWidth()) { onPick(pl) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        placeholder = { Text("New playlist…") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    GlassCircleButton(icon = Icons.Default.Add, contentDescription = "Create", active = true, onClick = {
                        if (newName.isNotBlank()) { onCreate(newName); newName = "" }
                    })
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done", color = Play8Green) } }
    )
}
