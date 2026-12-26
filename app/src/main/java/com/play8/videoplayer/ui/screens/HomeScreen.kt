package com.play8.videoplayer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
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
import com.play8.videoplayer.ui.components.GlassCard
import com.play8.videoplayer.ui.components.GlassIconButton
import com.play8.videoplayer.ui.components.GlassPill
import com.play8.videoplayer.ui.theme.Play8Background
import com.play8.videoplayer.ui.theme.Play8Cyan
import com.play8.videoplayer.ui.theme.Play8GlassStrong
import com.play8.videoplayer.ui.theme.Play8Teal
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.MainViewModel

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    hasStoragePermission: Boolean,
    onRequestPermission: () -> Unit,
    onPlayVideo: (VideoItem) -> Unit
) {
    val videos by viewModel.videos.collectAsState()
    val folders by viewModel.folders.collectAsState()
    val history by viewModel.history.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val playlistItems by viewModel.playlistItems.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()

    var currentTab by remember { mutableIntStateOf(0) }
    var searchVisible by remember { mutableStateOf(false) }
    var streamDialogVisible by remember { mutableStateOf(false) }
    var selectedFolder by remember { mutableStateOf<VideoFolder?>(null) }
    var playlistPickerVideo by remember { mutableStateOf<VideoItem?>(null) }

    val favoriteUris = remember(favorites) { favorites.map { it.uriString }.toSet() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A1B2A),
                        Play8Background,
                        Color(0xFF04070B)
                    )
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (selectedFolder != null && currentTab == 1) {
                                GlassIconButton(
                                    icon = Icons.Default.ArrowBack,
                                    contentDescription = "Back",
                                    onClick = { selectedFolder = null },
                                    size = 36.dp
                                )
                                Spacer(Modifier.width(10.dp))
                            }
                            Text(
                                text = when {
                                    currentTab == 1 && selectedFolder != null -> selectedFolder!!.name
                                    currentTab == 1 -> "Folders"
                                    currentTab == 2 -> "Playlists"
                                    currentTab == 3 -> "Vault"
                                    else -> "Play8"
                                },
                                color = Play8TextPrimary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassIconButton(
                                icon = Icons.Default.Link,
                                contentDescription = "Open stream URL",
                                onClick = { streamDialogVisible = true },
                                size = 38.dp
                            )
                            GlassIconButton(
                                icon = if (searchVisible) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = "Search",
                                onClick = {
                                    searchVisible = !searchVisible
                                    if (!searchVisible) viewModel.setSearchQuery("")
                                },
                                active = searchVisible,
                                size = 38.dp
                            )
                            GlassIconButton(
                                icon = Icons.Default.Refresh,
                                contentDescription = "Refresh",
                                onClick = { viewModel.refreshVideos() },
                                size = 38.dp
                            )
                        }
                    }

                    if (searchVisible) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = viewModel::setSearchQuery,
                            placeholder = { Text("Search videos or folders…", color = Play8TextSecondary) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Play8Cyan,
                                unfocusedBorderColor = Color(0x33FFFFFF),
                                focusedTextColor = Play8TextPrimary,
                                unfocusedTextColor = Play8TextPrimary,
                                focusedContainerColor = Color(0x550F1E2C),
                                unfocusedContainerColor = Color(0x440B1620)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Play8GlassStrong,
                    contentColor = Play8TextPrimary
                ) {
                    val items = listOf(
                        Triple(0, "Videos", Icons.Default.VideoLibrary),
                        Triple(1, "Folders", Icons.Default.Folder),
                        Triple(2, "Playlists", Icons.Default.PlaylistPlay),
                        Triple(3, "Vault", Icons.Default.Lock)
                    )
                    items.forEach { (idx, label, icon) ->
                        NavigationBarItem(
                            selected = currentTab == idx,
                            onClick = {
                                currentTab = idx
                                if (idx != 1) selectedFolder = null
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Play8Cyan,
                                selectedTextColor = Play8Cyan,
                                indicatorColor = Play8Cyan.copy(alpha = 0.16f),
                                unselectedIconColor = Play8TextSecondary,
                                unselectedTextColor = Play8TextSecondary
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (currentTab) {
                    0 -> {
                        if (!hasStoragePermission) {
                            PermissionPrompt(onRequestPermission = onRequestPermission)
                        } else {
                            VideosTab(
                                videos = videos,
                                history = history,
                                sortOption = sortOption,
                                favoriteUris = favoriteUris,
                                onSortChange = viewModel::setSortOption,
                                onPlay = onPlayVideo,
                                onResume = { entry ->
                                    val found = videos.firstOrNull { it.uriString == entry.uriString }
                                    onPlayVideo(
                                        found ?: VideoItem(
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
                                    )
                                },
                                onToggleFavorite = { video ->
                                    viewModel.toggleFavorite(video, video.uriString in favoriteUris)
                                },
                                onAddToPlaylist = { playlistPickerVideo = it },
                                onMoveToVault = { viewModel.moveVideoToVault(it) }
                            )
                        }
                    }

                    1 -> {
                        if (!hasStoragePermission) {
                            PermissionPrompt(onRequestPermission = onRequestPermission)
                        } else if (selectedFolder == null) {
                            FoldersTab(folders = folders, onSelect = { selectedFolder = it })
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(selectedFolder!!.videos, key = { it.id }) { video ->
                                    VideoRowCard(
                                        video = video,
                                        isFavorite = video.uriString in favoriteUris,
                                        onPlay = { onPlayVideo(video) },
                                        onToggleFavorite = {
                                            viewModel.toggleFavorite(video, video.uriString in favoriteUris)
                                        },
                                        onAddToPlaylist = { playlistPickerVideo = video },
                                        onMoveToVault = { viewModel.moveVideoToVault(video) }
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        PlaylistsTab(
                            playlists = playlists,
                            playlistItems = playlistItems,
                            favorites = favorites,
                            allVideos = videos,
                            onCreatePlaylist = viewModel::createPlaylist,
                            onDeletePlaylist = viewModel::deletePlaylist,
                            onPlay = onPlayVideo
                        )
                    }

                    3 -> {
                        VaultScreen(viewModel = viewModel, onPlayVideo = onPlayVideo)
                    }
                }
            }
        }
    }

    if (streamDialogVisible) {
        StreamUrlDialog(
            onDismiss = { streamDialogVisible = false },
            onPlayUrl = { url ->
                streamDialogVisible = false
                onPlayVideo(viewModel.buildNetworkVideoItem(url))
            }
        )
    }

    playlistPickerVideo?.let { video ->
        AddToPlaylistDialog(
            playlists = playlists,
            onDismiss = { playlistPickerVideo = null },
            onCreate = { name -> viewModel.createPlaylist(name) },
            onPick = { playlist ->
                viewModel.addVideoToPlaylist(playlist.id, video)
                playlistPickerVideo = null
            }
        )
    }
}

@Composable
private fun PermissionPrompt(onRequestPermission: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        GlassCard(modifier = Modifier.padding(28.dp)) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.VideoLibrary,
                    contentDescription = null,
                    tint = Play8Cyan,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text("Allow Video Access", color = Play8TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Play8 needs permission to scan and play videos stored on your phone.",
                    color = Play8TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(16.dp))
                GlassPill(text = "Grant Permission", selected = true, onClick = onRequestPermission)
            }
        }
    }
}

@Composable
private fun VideosTab(
    videos: List<VideoItem>,
    history: List<PlaybackHistoryEntity>,
    sortOption: SortOption,
    favoriteUris: Set<String>,
    onSortChange: (SortOption) -> Unit,
    onPlay: (VideoItem) -> Unit,
    onResume: (PlaybackHistoryEntity) -> Unit,
    onToggleFavorite: (VideoItem) -> Unit,
    onAddToPlaylist: (VideoItem) -> Unit,
    onMoveToVault: (VideoItem) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (history.isNotEmpty()) {
            item {
                Text(
                    "Continue Watching",
                    color = Play8TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(history, key = { it.uriString }) { entry ->
                        ContinueWatchingCard(entry = entry, onClick = { onResume(entry) })
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SortOption.entries) { option ->
                    GlassPill(
                        text = option.label,
                        selected = sortOption == option,
                        onClick = { onSortChange(option) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        if (videos.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No videos found on device.", color = Play8TextSecondary)
                }
            }
        } else {
            items(videos, key = { it.id }) { video ->
                VideoRowCard(
                    video = video,
                    isFavorite = video.uriString in favoriteUris,
                    onPlay = { onPlay(video) },
                    onToggleFavorite = { onToggleFavorite(video) },
                    onAddToPlaylist = { onAddToPlaylist(video) },
                    onMoveToVault = { onMoveToVault(video) }
                )
            }
        }
    }
}

@Composable
private fun ContinueWatchingCard(entry: PlaybackHistoryEntity, onClick: () -> Unit) {
    val progress = if (entry.durationMs > 0L) {
        (entry.positionMs.toFloat() / entry.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    GlassCard(
        modifier = Modifier.width(190.dp),
        cornerRadius = 16.dp,
        onClick = onClick
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(102.dp)
                    .background(Color(0xFF0E1D2B))
            ) {
                AsyncImage(
                    model = entry.uriString,
                    contentDescription = entry.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(34.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x99000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Play8Cyan)
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp),
                    color = Play8Cyan,
                    trackColor = Color(0x44FFFFFF)
                )
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = entry.title,
                    color = Play8TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatDuration(entry.positionMs)} / ${formatDuration(entry.durationMs)}",
                    color = Play8TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun VideoRowCard(
    video: VideoItem,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onMoveToVault: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        onClick = onPlay
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(116.dp)
                    .height(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0E1D2B))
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
                            .align(Alignment.BottomEnd)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xBB000000))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            formatDuration(video.durationMs),
                            color = Color.White,
                            fontSize = 10.sp
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    color = Play8TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                val res = if (video.height > 0) "${video.height}p • " else ""
                Text(
                    text = "$res${formatFileSize(video.sizeBytes)} • ${video.folderName}",
                    color = Play8TextSecondary,
                    fontSize = 11.sp,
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
                        .size(32.dp)
                        .clickable { menuExpanded = true }
                        .padding(4.dp)
                )
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(Color(0xFF102030))
                ) {
                    DropdownMenuItem(
                        text = { Text(if (isFavorite) "Remove Favorite" else "Add to Favorites", color = Play8TextPrimary) },
                        leadingIcon = {
                            Icon(
                                if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = Play8Cyan
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleFavorite()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Add to Playlist", color = Play8TextPrimary) },
                        leadingIcon = { Icon(Icons.Default.PlaylistPlay, contentDescription = null, tint = Play8Teal) },
                        onClick = {
                            menuExpanded = false
                            onAddToPlaylist()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Copy to Private Vault", color = Play8TextPrimary) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Play8Cyan) },
                        onClick = {
                            menuExpanded = false
                            onMoveToVault()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FoldersTab(folders: List<VideoFolder>, onSelect: (VideoFolder) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(folders, key = { it.path }) { folder ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                onClick = { onSelect(folder) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Play8Cyan.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null, tint = Play8Cyan)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(folder.name, color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${folder.count} videos • ${formatFileSize(folder.totalSizeBytes)}",
                            color = Play8TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistsTab(
    playlists: List<PlaylistEntity>,
    playlistItems: List<com.play8.videoplayer.data.db.PlaylistItemEntity>,
    favorites: List<com.play8.videoplayer.data.db.FavoriteEntity>,
    allVideos: List<VideoItem>,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (PlaylistEntity) -> Unit,
    onPlay: (VideoItem) -> Unit
) {
    var createDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Favorites (${favorites.size})", color = Play8TextPrimary, fontWeight = FontWeight.SemiBold)
                GlassPill(text = "+ New Playlist", selected = true, onClick = { createDialog = true })
            }
        }

        if (favorites.isNotEmpty()) {
            items(favorites, key = { it.uriString }) { fav ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val video = allVideos.firstOrNull { it.uriString == fav.uriString }
                        onPlay(
                            video ?: VideoItem(
                                id = fav.uriString.hashCode().toLong(),
                                title = fav.title,
                                uriString = fav.uriString,
                                path = "",
                                folderName = "Favorites",
                                folderPath = "",
                                durationMs = 0L,
                                sizeBytes = 0L,
                                width = 0,
                                height = 0,
                                dateAddedSec = fav.addedAt / 1000L
                            )
                        )
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Play8Cyan)
                        Spacer(Modifier.width(12.dp))
                        Text(fav.title, color = Play8TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Custom Playlists (${playlists.size})", color = Play8TextPrimary, fontWeight = FontWeight.SemiBold)
        }

        items(playlists, key = { it.id }) { pl ->
            val itemsInPl = playlistItems.filter { it.playlistId == pl.id }
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlaylistPlay, contentDescription = null, tint = Play8Teal)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "${pl.name} (${itemsInPl.size})",
                                color = Play8TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete playlist",
                            tint = Play8TextSecondary,
                            modifier = Modifier.clickable { onDeletePlaylist(pl) }
                        )
                    }
                    itemsInPl.take(5).forEach { entry ->
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "• ${entry.title}",
                            color = Play8TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val v = allVideos.firstOrNull { it.uriString == entry.uriString }
                                    onPlay(
                                        v ?: VideoItem(
                                            id = entry.uriString.hashCode().toLong(),
                                            title = entry.title,
                                            uriString = entry.uriString,
                                            path = "",
                                            folderName = pl.name,
                                            folderPath = "",
                                            durationMs = 0L,
                                            sizeBytes = 0L,
                                            width = 0,
                                            height = 0,
                                            dateAddedSec = entry.addedAt / 1000L
                                        )
                                    )
                                }
                        )
                    }
                }
            }
        }
    }

    if (createDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { createDialog = false },
            containerColor = Color(0xFF0E1D2B),
            title = { Text("New Playlist", color = Play8TextPrimary) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Playlist name", color = Play8TextSecondary) },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onCreatePlaylist(name)
                    createDialog = false
                }) { Text("Create", color = Play8Cyan) }
            },
            dismissButton = {
                TextButton(onClick = { createDialog = false }) { Text("Cancel", color = Play8TextSecondary) }
            }
        )
    }
}

@Composable
private fun StreamUrlDialog(onDismiss: () -> Unit, onPlayUrl: (String) -> Unit) {
    var url by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E1D2B),
        title = { Text("Play Network Stream", color = Play8TextPrimary) },
        text = {
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                placeholder = { Text("https://example.com/video.m3u8", color = Play8TextSecondary) },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { if (url.isNotBlank()) onPlayUrl(url) }) {
                Text("Play", color = Play8Cyan)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Play8TextSecondary) }
        }
    )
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
        containerColor = Color(0xFF0E1D2B),
        title = { Text("Add to Playlist", color = Play8TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                playlists.forEach { pl ->
                    GlassPill(
                        text = pl.name,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onPick(pl) }
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        placeholder = { Text("New playlist…", color = Play8TextSecondary) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    GlassIconButton(
                        icon = Icons.Default.Add,
                        contentDescription = "Create",
                        onClick = {
                            if (newName.isNotBlank()) {
                                onCreate(newName)
                                newName = ""
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = Play8Cyan) }
        }
    )
}
