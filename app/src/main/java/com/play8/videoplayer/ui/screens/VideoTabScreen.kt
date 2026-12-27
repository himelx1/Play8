package com.play8.videoplayer.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.play8.videoplayer.data.db.CourseEntity
import com.play8.videoplayer.data.db.PlaylistEntity
import com.play8.videoplayer.data.model.FolderSortOption
import com.play8.videoplayer.data.model.SortDirection
import com.play8.videoplayer.data.model.SortOption
import com.play8.videoplayer.data.model.VideoFolder
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.data.model.formatFileSize
import com.play8.videoplayer.ui.components.AccentPill
import com.play8.videoplayer.ui.components.DarkCard
import com.play8.videoplayer.ui.components.FastVideoThumbnail
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.MediaInfoDialog
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.components.VideoSkeletonRow
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun VideoTabScreen(
    viewModel: Play8ViewModel,
    hasStoragePermission: Boolean,
    onRequestPermission: () -> Unit,
    onPlayQueue: (List<VideoItem>, Int) -> Unit,
    onOpenFolder: (VideoFolder) -> Unit,
    onOpenPlaylist: (PlaylistEntity) -> Unit,
    onOpenCourse: (CourseEntity) -> Unit,
    onOpenCourseEditor: (VideoItem) -> Unit,
    onOpenConverter: () -> Unit,
    onScheduleReminderFor: (VideoItem) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalPlay8Palette.current
    val videos by viewModel.videos.collectAsState()
    val folders by viewModel.folders.collectAsState()
    val history by viewModel.history.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val playlistItems by viewModel.playlistItems.collectAsState()
    val courses by viewModel.courses.collectAsState()
    val allLectures by viewModel.allLectures.collectAsState()
    val currentVideo by viewModel.currentVideo.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val watchedUris by viewModel.watchedUris.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()

    // Independent per-tab sort & grid state
    val subTab by viewModel.videoSubTab.collectAsState()
    val videoSortOption by viewModel.videoSortOption.collectAsState()
    val videoSortDir by viewModel.videoSortDirection.collectAsState()
    val isVideoGrid by viewModel.isVideoGridMode.collectAsState()
    val folderSortOption by viewModel.folderSortOption.collectAsState()
    val folderSortDir by viewModel.folderSortDirection.collectAsState()
    val isFolderGrid by viewModel.isFolderGridMode.collectAsState()
    val isPlaylistGrid by viewModel.isPlaylistGridMode.collectAsState()

    var searchOpen by remember { mutableStateOf(false) }
    var sortMenuOpen by remember { mutableStateOf(false) }
    var addToPlaylistTarget by remember { mutableStateOf<VideoItem?>(null) }
    var newPlaylistDialog by remember { mutableStateOf(false) }
    var editPlaylistTarget by remember { mutableStateOf<PlaylistEntity?>(null) }
    var coverPlaylistId by remember { mutableStateOf<Long?>(null) }
    var renameFolderTarget by remember { mutableStateOf<VideoFolder?>(null) }
    var infoVideoTarget by remember { mutableStateOf<VideoItem?>(null) }
    var infoFolderTarget by remember { mutableStateOf<VideoFolder?>(null) }

    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val pid = coverPlaylistId
        coverPlaylistId = null
        if (uri != null && pid != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            viewModel.updatePlaylistCover(pid, uri.toString())
        }
    }

    val ptrState = rememberPullToRefreshState()
    if (ptrState.isRefreshing) {
        LaunchedEffect(true) {
            viewModel.refreshMedia()
            kotlinx.coroutines.delay(4500L)
            if (ptrState.isRefreshing) ptrState.endRefresh()
        }
    }
    LaunchedEffect(isScanning) {
        if (!isScanning && ptrState.isRefreshing) {
            ptrState.endRefresh()
        }
    }

    // Long-press multi-select state
    var selectedUris by remember { mutableStateOf(setOf<String>()) }
    LaunchedEffect(videos) {
        if (selectedUris.isNotEmpty()) {
            val valid = videos.map { it.uriString }.toSet()
            selectedUris = selectedUris.intersect(valid)
        }
    }
    var deletePlaylistTarget by remember { mutableStateOf<PlaylistEntity?>(null) }
    var confirmBulkDelete by remember { mutableStateOf(false) }
    val inSelectMode = selectedUris.isNotEmpty()
    val favUris = remember(favorites) { favorites.map { it.uriString }.toSet() }

    fun toggleSelect(uri: String) {
        selectedUris = if (uri in selectedUris) selectedUris - uri else selectedUris + uri
    }

    val activeIsGrid = when (subTab) {
        0 -> isVideoGrid
        1 -> isFolderGrid
        else -> isPlaylistGrid
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(ptrState.nestedScrollConnection)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // Multi-Select Action Bar OR Normal Top Bar
            if (inSelectMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surface30.copy(alpha = 0.95f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassCircleButton(Icons.Default.Close, "Cancel", size = 34.dp, iconSize = 16.dp) {
                        selectedUris = emptySet()
                    }
                    Text("${selectedUris.size} selected", color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    FilterPill(if (selectedUris.size == videos.size) "None" else "All", selected = false) {
                        selectedUris = if (selectedUris.size == videos.size) emptySet() else videos.map { it.uriString }.toSet()
                    }
                    if (selectedUris.size == 1) {
                        val single = videos.firstOrNull { it.uriString in selectedUris }
                        if (single != null) {
                            GlassCircleButton(Play8Icons.Bell, "Reminder", size = 34.dp, iconSize = 17.dp) {
                                onScheduleReminderFor(single)
                                selectedUris = emptySet()
                            }
                            if (single.durationMs >= 30 * 60_000L) {
                                GlassCircleButton(Play8Icons.Course, "Create Course", active = true, size = 34.dp, iconSize = 17.dp) {
                                    onOpenCourseEditor(single)
                                    selectedUris = emptySet()
                                }
                            }
                        }
                    }
                    GlassCircleButton(Icons.Default.Delete, "Delete", size = 34.dp, iconSize = 17.dp) {
                        confirmBulkDelete = true
                    }
                }
            } else {
                // Normal Top Bar: PLAY8 Logo + Search Icon
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (searchOpen) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = viewModel::setSearchQuery,
                            placeholder = { Text("Search videos or folders…", color = Play8TextSecondary) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            trailingIcon = {
                                IconButton(onClick = { viewModel.setSearchQuery(""); searchOpen = false }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Play8TextPrimary)
                                }
                            }
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Text("PLAY", color = Play8TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                            Text("8", color = palette.accent, fontSize = 25.sp, fontWeight = FontWeight.Black)
                        }
                        GlassCircleButton(Icons.Default.Search, "Search", size = 40.dp) { searchOpen = true }
                    }
                }
            }

            if (!hasStoragePermission) {
                Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Play8Icons.VideoTab, contentDescription = null, tint = palette.accent, modifier = Modifier.size(56.dp))
                        Text("Allow storage access", color = Play8TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        AccentPill(label = "Grant Permission") { onRequestPermission() }
                    }
                }
                return@Column
            }

            // Continue Watching / History horizontal row
            if (history.isNotEmpty() && searchQuery.isBlank() && !inSelectMode) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(history.take(10), key = { it.uriString }) { h ->
                        val matched = videos.firstOrNull { it.uriString == h.uriString }
                        val frac = if (h.durationMs > 0L) (h.positionMs.toFloat() / h.durationMs).coerceIn(0f, 1f) else 0f
                        Column(
                            modifier = Modifier.width(142.dp).clickable {
                                if (matched != null) onPlayQueue(videos, videos.indexOf(matched))
                                else onPlayQueue(listOf(VideoItem(h.uriString.hashCode().toLong(), h.title, h.uriString, "", "History", "", h.durationMs, 0L, 0, 0, 0L, isNetworkStream = h.isNetworkStream)), 0)
                            }
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(12.dp)).background(palette.surface30)) {
                                FastVideoThumbnail(h.uriString, h.title, Modifier.fillMaxSize())
                                Box(
                                    modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp).clip(RoundedCornerShape(5.dp)).background(Color.Black.copy(alpha = 0.72f)).padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(formatDuration(h.durationMs), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Box(modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().height(3.dp).background(Color.White.copy(alpha = 0.2f))) {
                                    Box(modifier = Modifier.fillMaxWidth(frac).height(3.dp).background(palette.accent))
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(h.title, color = Play8TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // Dynamic Sub-Tab Bar: Video | Folder | Playlist + independent Sort/Add/Grid-List controls
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.weight(1f)) {
                    listOf("Video", "Folder", "Playlist").forEachIndexed { idx, label ->
                        val selected = subTab == idx
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { viewModel.setVideoSubTab(idx) }) {
                            Text(
                                label,
                                color = if (selected) palette.accent else Play8TextSecondary,
                                fontSize = 15.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(3.dp))
                            Box(modifier = Modifier.width(if (selected) 28.dp else 0.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(palette.accent))
                        }
                    }
                }

                // Independent Sort menus for Video & Folder
                if (subTab == 0 || subTab == 1) {
                    Box {
                        GlassCircleButton(Play8Icons.Sort, "Sort", size = 34.dp, iconSize = 17.dp) { sortMenuOpen = true }
                        DropdownMenu(expanded = sortMenuOpen, onDismissRequest = { sortMenuOpen = false }, modifier = Modifier.background(palette.surface30)) {
                            if (subTab == 0) {
                                SortOption.entries.forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text("${if (opt == videoSortOption) "✓ " else ""}${opt.label}", color = Play8TextPrimary) },
                                        onClick = { viewModel.setVideoSortOption(opt); sortMenuOpen = false }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Order: ${if (videoSortDir == SortDirection.DESC) "New → Old" else "Old → New"}", color = palette.accent, fontWeight = FontWeight.Bold) },
                                    onClick = { viewModel.toggleVideoSortDirection(); sortMenuOpen = false }
                                )
                            } else {
                                FolderSortOption.entries.forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text("${if (opt == folderSortOption) "✓ " else ""}${opt.label}", color = Play8TextPrimary) },
                                        onClick = { viewModel.setFolderSortOption(opt); sortMenuOpen = false }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Order: ${if (folderSortDir == SortDirection.DESC) "High → Low" else "Low → High"}", color = palette.accent, fontWeight = FontWeight.Bold) },
                                    onClick = { viewModel.toggleFolderSortDirection(); sortMenuOpen = false }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                }
                if (subTab == 2) {
                    GlassCircleButton(Icons.Default.Add, "New Playlist", active = true, size = 34.dp, iconSize = 17.dp) { newPlaylistDialog = true }
                    Spacer(Modifier.width(8.dp))
                }
                // Independent Grid/List toggle per sub-tab
                GlassCircleButton(
                    if (activeIsGrid) Play8Icons.ListView else Play8Icons.Grid,
                    "View Mode",
                    size = 34.dp, iconSize = 17.dp
                ) {
                    when (subTab) {
                        0 -> viewModel.toggleVideoGridMode()
                        1 -> viewModel.toggleFolderGridMode()
                        else -> viewModel.togglePlaylistGridMode()
                    }
                }
            }

            // Content area
            when (subTab) {
                0 -> {
                    if (isScanning && videos.isEmpty()) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            repeat(5) { VideoSkeletonRow() }
                        }
                    } else if (videos.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Play8Icons.VideoTab, null, tint = palette.accent.copy(alpha = 0.7f), modifier = Modifier.size(44.dp))
                                Text("No videos found", color = Play8TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("Pull down to refresh or check your search filter.", color = Play8TextSecondary, fontSize = 12.sp)
                            }
                        }
                    } else if (isVideoGrid) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 148.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(videos, key = { _, v -> v.id }) { idx, video ->
                                val isSelected = video.uriString in selectedUris
                                val isActive = currentVideo?.uriString == video.uriString
                                val isWatched = video.uriString in watchedUris
                                VideoGridCard(
                                    video = video,
                                    isFav = video.uriString in favUris,
                                    isSelected = isSelected,
                                    isPlayingNow = isActive,
                                    isWatched = isWatched,
                                    onClick = { if (inSelectMode) toggleSelect(video.uriString) else onPlayQueue(videos, idx) },
                                    onLongClick = { toggleSelect(video.uriString) },
                                    onFavorite = { viewModel.toggleFavorite(video, video.uriString in favUris) },
                                    onAddToPlaylist = { addToPlaylistTarget = video },
                                    onMoveToVault = { viewModel.moveToVault(video) },
                                    onCreateCourse = {
                                        if (video.durationMs < 30 * 60_000L) Toast.makeText(context, "Course requires video 30+ min", Toast.LENGTH_SHORT).show()
                                        else onOpenCourseEditor(video)
                                    },
                                    onReminder = { onScheduleReminderFor(video) },
                                    onConvert = { onOpenConverter() },
                                    onShare = { shareVideo(context, video) },
                                    onInfo = { infoVideoTarget = video },
                                    onToggleWatched = { viewModel.toggleWatched(video.uriString, video.title, video.durationMs, !isWatched) },
                                    onDelete = { viewModel.requestDeleteVideos(listOf(video)) }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 148.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            itemsIndexed(videos, key = { _, v -> v.id }) { idx, video ->
                                val isSelected = video.uriString in selectedUris
                                val isActive = currentVideo?.uriString == video.uriString
                                val isWatched = video.uriString in watchedUris
                                VideoListCard(
                                    video = video,
                                    isFav = video.uriString in favUris,
                                    isSelected = isSelected,
                                    isPlayingNow = isActive,
                                    isWatched = isWatched,
                                    onClick = { if (inSelectMode) toggleSelect(video.uriString) else onPlayQueue(videos, idx) },
                                    onLongClick = { toggleSelect(video.uriString) },
                                    onFavorite = { viewModel.toggleFavorite(video, video.uriString in favUris) },
                                    onAddToPlaylist = { addToPlaylistTarget = video },
                                    onMoveToVault = { viewModel.moveToVault(video) },
                                    onCreateCourse = {
                                        if (video.durationMs < 30 * 60_000L) Toast.makeText(context, "Course requires video 30+ min", Toast.LENGTH_SHORT).show()
                                        else onOpenCourseEditor(video)
                                    },
                                    onReminder = { onScheduleReminderFor(video) },
                                    onConvert = { onOpenConverter() },
                                    onShare = { shareVideo(context, video) },
                                    onInfo = { infoVideoTarget = video },
                                    onToggleWatched = { viewModel.toggleWatched(video.uriString, video.title, video.durationMs, !isWatched) },
                                    onDelete = { viewModel.requestDeleteVideos(listOf(video)) }
                                )
                            }
                        }
                    }
                }

                // Folder tab with Pin, Rename, Info, Hide + 4-thumb strip + independent Grid/List
                1 -> {
                    if (isFolderGrid) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 148.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            gridItems(folders, key = { it.path }) { folder ->
                                var fMenu by remember { mutableStateOf(false) }
                                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenFolder(folder) }) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(10.dp)).background(palette.surface30)) {
                                            folder.videos.firstOrNull()?.let { FastVideoThumbnail(it.uriString, folder.name, Modifier.fillMaxSize()) }
                                            if (folder.isPinned) {
                                                Box(
                                                    modifier = Modifier.align(Alignment.TopStart).padding(5.dp).size(22.dp).clip(CircleShape).background(palette.accent),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Play8Icons.Pin, contentDescription = "Pinned", tint = palette.onAccent, modifier = Modifier.size(12.dp))
                                                }
                                            }
                                            Box(modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp).clip(RoundedCornerShape(6.dp)).background(Color.Black.copy(alpha = 0.72f)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                                Text("${folder.count}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(folder.name, color = Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(formatFileSize(folder.totalSizeBytes), color = Play8TextSecondary, fontSize = 11.sp)
                                            }
                                            Box {
                                                IconButton(onClick = { fMenu = true }, modifier = Modifier.size(26.dp)) {
                                                    Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Play8TextSecondary, modifier = Modifier.size(18.dp))
                                                }
                                                FolderActionMenu(
                                                    expanded = fMenu,
                                                    onDismiss = { fMenu = false },
                                                    isPinned = folder.isPinned,
                                                    onTogglePin = { viewModel.togglePinFolder(folder) },
                                                    onRename = { renameFolderTarget = folder },
                                                    onInfo = { infoFolderTarget = folder },
                                                    onHide = { viewModel.hideFolder(folder) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 148.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(folders, key = { it.path }) { folder ->
                                var fMenu by remember { mutableStateOf(false) }
                                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenFolder(folder) }) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(palette.accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                                                Icon(if (folder.isPinned) Play8Icons.Pin else Play8Icons.Folder, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(folder.name, color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("${folder.count} videos • ${formatFileSize(folder.totalSizeBytes)}", color = Play8TextSecondary, fontSize = 11.sp)
                                            }
                                            Box {
                                                IconButton(onClick = { fMenu = true }) { Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Play8TextSecondary) }
                                                FolderActionMenu(
                                                    expanded = fMenu,
                                                    onDismiss = { fMenu = false },
                                                    isPinned = folder.isPinned,
                                                    onTogglePin = { viewModel.togglePinFolder(folder) },
                                                    onRename = { renameFolderTarget = folder },
                                                    onInfo = { infoFolderTarget = folder },
                                                    onHide = { viewModel.hideFolder(folder) }
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        // 4-Thumbnail Horizontal Preview Strip
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            folder.videos.take(4).forEach { thumb ->
                                                Box(modifier = Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(8.dp)).background(palette.surface30)) {
                                                    FastVideoThumbnail(thumb.uriString, thumb.title, Modifier.fillMaxSize())
                                                    Box(modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp).clip(RoundedCornerShape(4.dp)).background(Color.Black.copy(alpha = 0.65f)).padding(horizontal = 3.dp, vertical = 1.dp)) {
                                                        Text(formatDuration(thumb.durationMs), color = Color.White, fontSize = 8.sp)
                                                    }
                                                }
                                            }
                                            repeat((4 - folder.videos.take(4).size).coerceAtLeast(0)) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Playlist tab: independent Grid/List toggle, custom covers, 3-dot menus, separate Favorites
                2 -> {
                    if (isPlaylistGrid) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 148.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (courses.isNotEmpty()) {
                                item(span = { GridItemSpan(2) }) {
                                    Text("Courses (${courses.size})", color = palette.accent, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                gridItems(courses, key = { "cg_${it.id}" }) { c ->
                                    val lecs = allLectures.filter { it.courseId == c.id }
                                    val done = lecs.count { it.completed }
                                    val frac = if (lecs.isNotEmpty()) done.toFloat() / lecs.size else 0f
                                    DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenCourse(c) }) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(10.dp)).background(palette.surface30)) {
                                                if (!c.coverUri.isNullOrBlank()) {
                                                    AsyncImage(model = c.coverUri, contentDescription = c.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                                } else {
                                                    FastVideoThumbnail(c.sourceUri, c.title, Modifier.fillMaxSize())
                                                }
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Text(c.title, color = Play8TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("$done/${lecs.size} lectures", color = Play8TextSecondary, fontSize = 10.sp)
                                            Spacer(Modifier.height(4.dp))
                                            Box(modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.14f))) {
                                                Box(modifier = Modifier.fillMaxWidth(frac).height(3.dp).clip(RoundedCornerShape(2.dp)).background(palette.accent))
                                            }
                                        }
                                    }
                                }
                            }

                            item(span = { GridItemSpan(2) }) {
                                Text("Playlists (${playlists.size})", color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 6.dp))
                            }
                            if (playlists.isEmpty()) {
                                item(span = { GridItemSpan(2) }) {
                                    Text("Tap + above to create a playlist.", color = Play8TextSecondary, fontSize = 13.sp)
                                }
                            } else {
                                gridItems(playlists, key = { "pg_${it.id}" }) { p ->
                                    val count = playlistItems.count { it.playlistId == p.id }
                                    var pMenu by remember { mutableStateOf(false) }
                                    DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenPlaylist(p) }) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Box(
                                                modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(10.dp)).background(palette.accent.copy(alpha = 0.16f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (!p.coverUri.isNullOrBlank()) {
                                                    AsyncImage(model = p.coverUri, contentDescription = p.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                                } else {
                                                    Icon(Play8Icons.Serial, contentDescription = null, tint = palette.accent, modifier = Modifier.size(34.dp))
                                                }
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(p.name, color = Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text("$count videos", color = Play8TextSecondary, fontSize = 10.sp)
                                                }
                                                Box {
                                                    IconButton(onClick = { pMenu = true }, modifier = Modifier.size(26.dp)) {
                                                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Play8TextSecondary, modifier = Modifier.size(18.dp))
                                                    }
                                                    PlaylistActionMenu(
                                                        expanded = pMenu,
                                                        onDismiss = { pMenu = false },
                                                        onRename = { editPlaylistTarget = p },
                                                        onChangeCover = { coverPlaylistId = p.id; coverPicker.launch(arrayOf("image/*")) },
                                                        onDelete = { deletePlaylistTarget = p }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(span = { GridItemSpan(2) }) {
                                Text("Favorites (${favorites.size})", color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 6.dp))
                            }
                            if (favorites.isEmpty()) {
                                item(span = { GridItemSpan(2) }) {
                                    Text("No favorites yet.", color = Play8TextSecondary, fontSize = 13.sp)
                                }
                            } else {
                                gridItems(favorites, key = { "fg_${it.uriString}" }) { fav ->
                                    val matched = videos.firstOrNull { it.uriString == fav.uriString }
                                    DarkCard(modifier = Modifier.fillMaxWidth(), onClick = {
                                        if (matched != null) onPlayQueue(videos, videos.indexOf(matched))
                                        else onPlayQueue(listOf(VideoItem(fav.uriString.hashCode().toLong(), fav.title, fav.uriString, "", fav.folderName, "", fav.durationMs, fav.sizeBytes, 0, 0, fav.addedAt / 1000L)), 0)
                                    }) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(10.dp)).background(palette.surface30)) {
                                                FastVideoThumbnail(fav.uriString, fav.title, Modifier.fillMaxSize())
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Text(fav.title, color = Play8TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(formatDuration(fav.durationMs), color = Play8TextSecondary, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 148.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (courses.isNotEmpty()) {
                                item { Text("Courses (${courses.size})", color = palette.accent, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold) }
                                items(courses, key = { "c_${it.id}" }) { c ->
                                    val lecs = allLectures.filter { it.courseId == c.id }
                                    val done = lecs.count { it.completed }
                                    val frac = if (lecs.isNotEmpty()) done.toFloat() / lecs.size else 0f
                                    DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenCourse(c) }) {
                                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.width(84.dp).height(52.dp).clip(RoundedCornerShape(10.dp)).background(palette.surface30)) {
                                                if (!c.coverUri.isNullOrBlank()) {
                                                    AsyncImage(model = c.coverUri, contentDescription = c.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                                } else {
                                                    FastVideoThumbnail(c.sourceUri, c.title, Modifier.fillMaxSize())
                                                }
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(c.title, color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("$done / ${lecs.size} lectures completed", color = Play8TextSecondary, fontSize = 11.sp)
                                                Spacer(Modifier.height(5.dp))
                                                Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.14f))) {
                                                    Box(modifier = Modifier.fillMaxWidth(frac).height(4.dp).clip(RoundedCornerShape(2.dp)).background(palette.accent))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item { Text("Playlists (${playlists.size})", color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold) }
                            if (playlists.isEmpty()) {
                                item { Text("Tap + above to create a playlist.", color = Play8TextSecondary, fontSize = 13.sp) }
                            } else {
                                items(playlists, key = { "p_${it.id}" }) { p ->
                                    val count = playlistItems.count { it.playlistId == p.id }
                                    var pMenu by remember { mutableStateOf(false) }
                                    DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenPlaylist(p) }) {
                                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(palette.accent.copy(alpha = 0.18f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (!p.coverUri.isNullOrBlank()) {
                                                    AsyncImage(model = p.coverUri, contentDescription = p.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                                } else {
                                                    Icon(Play8Icons.Serial, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                                                }
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(p.name, color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                                Text("$count videos", color = Play8TextSecondary, fontSize = 12.sp)
                                            }
                                            Box {
                                                IconButton(onClick = { pMenu = true }) { Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Play8TextSecondary) }
                                                PlaylistActionMenu(
                                                    expanded = pMenu,
                                                    onDismiss = { pMenu = false },
                                                    onRename = { editPlaylistTarget = p },
                                                    onChangeCover = { coverPlaylistId = p.id; coverPicker.launch(arrayOf("image/*")) },
                                                    onDelete = { deletePlaylistTarget = p }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item { Text("Favorites (${favorites.size})", color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 6.dp)) }
                            if (favorites.isEmpty()) {
                                item { Text("No favorites yet.", color = Play8TextSecondary, fontSize = 13.sp) }
                            } else {
                                items(favorites, key = { "f_${it.uriString}" }) { fav ->
                                    val matched = videos.firstOrNull { it.uriString == fav.uriString }
                                    DarkCard(modifier = Modifier.fillMaxWidth(), onClick = {
                                        if (matched != null) onPlayQueue(videos, videos.indexOf(matched))
                                        else onPlayQueue(listOf(VideoItem(fav.uriString.hashCode().toLong(), fav.title, fav.uriString, "", fav.folderName, "", fav.durationMs, fav.sizeBytes, 0, 0, fav.addedAt / 1000L)), 0)
                                    }) {
                                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                            FastVideoThumbnail(fav.uriString, fav.title, Modifier.width(96.dp).height(56.dp).clip(RoundedCornerShape(10.dp)))
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(fav.title, color = Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                Text("${formatDuration(fav.durationMs)} • ${fav.folderName}", color = Play8TextSecondary, fontSize = 11.sp)
                                            }
                                            IconButton(onClick = { viewModel.toggleFavorite(VideoItem(0, fav.title, fav.uriString, "", "", "", fav.durationMs, fav.sizeBytes, 0, 0, 0), true) }) {
                                                Icon(Icons.Default.Favorite, contentDescription = "Unfavorite", tint = palette.accent)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (ptrState.isRefreshing || ptrState.progress > 0f) {
            PullToRefreshContainer(
                state = ptrState,
                modifier = Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.statusBars),
                containerColor = palette.surface30,
                contentColor = palette.accent
            )
        }
    }

    // Dialogs
    if (newPlaylistDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { newPlaylistDialog = false },
            containerColor = palette.surface30,
            title = { Text("New Playlist", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = { OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Playlist name") }, singleLine = true) },
            confirmButton = { TextButton(onClick = { viewModel.createPlaylist(name); newPlaylistDialog = false }) { Text("Create", color = palette.accent, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton(onClick = { newPlaylistDialog = false }) { Text("Cancel", color = Play8TextSecondary) } }
        )
    }

    editPlaylistTarget?.let { p ->
        var newName by remember(p.id) { mutableStateOf(p.name) }
        AlertDialog(
            onDismissRequest = { editPlaylistTarget = null },
            containerColor = palette.surface30,
            title = { Text("Rename Playlist", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = { OutlinedTextField(value = newName, onValueChange = { newName = it }, singleLine = true) },
            confirmButton = { TextButton(onClick = { viewModel.renamePlaylist(p.id, newName); editPlaylistTarget = null }) { Text("Save", color = palette.accent, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton(onClick = { editPlaylistTarget = null }) { Text("Cancel", color = Play8TextSecondary) } }
        )
    }

    renameFolderTarget?.let { folder ->
        var newName by remember(folder.path) { mutableStateOf(folder.name) }
        AlertDialog(
            onDismissRequest = { renameFolderTarget = null },
            containerColor = palette.surface30,
            title = { Text("Rename Folder", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = { OutlinedTextField(value = newName, onValueChange = { newName = it }, singleLine = true) },
            confirmButton = { TextButton(onClick = { viewModel.renameFolder(folder, newName); renameFolderTarget = null }) { Text("Rename", color = palette.accent, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton(onClick = { renameFolderTarget = null }) { Text("Cancel", color = Play8TextSecondary) } }
        )
    }

    addToPlaylistTarget?.let { v ->
        AlertDialog(
            onDismissRequest = { addToPlaylistTarget = null },
            containerColor = palette.surface30,
            title = { Text("Add to Playlist", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    playlists.forEach { p ->
                        FilterPill(p.name, selected = false, modifier = Modifier.fillMaxWidth()) {
                            viewModel.addToPlaylist(p.id, v); addToPlaylistTarget = null
                        }
                    }
                    if (playlists.isEmpty()) Text("Create a playlist first.", color = Play8TextSecondary)
                }
            },
            confirmButton = { TextButton(onClick = { addToPlaylistTarget = null }) { Text("Close", color = palette.accent) } }
        )
    }

    if (confirmBulkDelete) {
        val count = selectedUris.size
        AlertDialog(
            onDismissRequest = { confirmBulkDelete = false },
            containerColor = palette.surface30,
            title = { Text("Delete $count video${if (count == 1) "" else "s"}?", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("This will ask Android to permanently remove the selected item${if (count == 1) "" else "s"} from your device.", color = Play8TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    val toDelete = videos.filter { it.uriString in selectedUris }
                    viewModel.requestDeleteVideos(toDelete)
                    selectedUris = emptySet()
                    confirmBulkDelete = false
                }) { Text("Delete", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmBulkDelete = false }) { Text("Cancel", color = Play8TextSecondary) }
            }
        )
    }

    deletePlaylistTarget?.let { p ->
        AlertDialog(
            onDismissRequest = { deletePlaylistTarget = null },
            containerColor = palette.surface30,
            title = { Text("Delete Playlist?", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Remove \"${p.name}\"? Your videos will NOT be deleted from your phone.", color = Play8TextSecondary) },
            confirmButton = {
                TextButton(onClick = { viewModel.deletePlaylist(p); deletePlaylistTarget = null }) {
                    Text("Delete", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletePlaylistTarget = null }) { Text("Cancel", color = Play8TextSecondary) }
            }
        )
    }

    infoVideoTarget?.let { v ->
        MediaInfoDialog(video = v, onDismiss = { infoVideoTarget = null })
    }

    infoFolderTarget?.let { f ->
        MediaInfoDialog(folder = f, onDismiss = { infoFolderTarget = null })
    }
}

@Composable
private fun FolderActionMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onRename: () -> Unit,
    onInfo: () -> Unit,
    onHide: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss, modifier = Modifier.background(palette.surface30)) {
        DropdownMenuItem(
            leadingIcon = { Icon(Play8Icons.Pin, null, tint = palette.accent, modifier = Modifier.size(18.dp)) },
            text = { Text(if (isPinned) "Unpin" else "Pin to top", color = Play8TextPrimary) },
            onClick = { onTogglePin(); onDismiss() }
        )
        DropdownMenuItem(
            leadingIcon = { Icon(Icons.Default.Edit, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) },
            text = { Text("Rename", color = Play8TextPrimary) },
            onClick = { onRename(); onDismiss() }
        )
        DropdownMenuItem(
            leadingIcon = { Icon(Play8Icons.Info, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) },
            text = { Text("Info", color = Play8TextPrimary) },
            onClick = { onInfo(); onDismiss() }
        )
        DropdownMenuItem(
            leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF5252), modifier = Modifier.size(18.dp)) },
            text = { Text("Hide Folder", color = Color(0xFFFF5252)) },
            onClick = { onHide(); onDismiss() }
        )
    }
}

@Composable
private fun PlaylistActionMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onChangeCover: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss, modifier = Modifier.background(palette.surface30)) {
        DropdownMenuItem(
            leadingIcon = { Icon(Icons.Default.Edit, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) },
            text = { Text("Rename", color = Play8TextPrimary) },
            onClick = { onRename(); onDismiss() }
        )
        DropdownMenuItem(
            leadingIcon = { Icon(Play8Icons.Info, null, tint = palette.accent, modifier = Modifier.size(18.dp)) },
            text = { Text("Change Cover", color = Play8TextPrimary) },
            onClick = { onChangeCover(); onDismiss() }
        )
        DropdownMenuItem(
            leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF5252), modifier = Modifier.size(18.dp)) },
            text = { Text("Delete", color = Color(0xFFFF5252)) },
            onClick = { onDelete(); onDismiss() }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoListCard(
    video: VideoItem,
    isFav: Boolean,
    isSelected: Boolean = false,
    isPlayingNow: Boolean = false,
    isWatched: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onMoveToVault: () -> Unit,
    onCreateCourse: () -> Unit,
    onReminder: () -> Unit,
    onConvert: () -> Unit = {},
    onShare: () -> Unit = {},
    onInfo: () -> Unit = {},
    onToggleWatched: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    val palette = LocalPlay8Palette.current
    var menuOpen by remember { mutableStateOf(false) }

    DarkCard(
        modifier = Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLongClick),
        highlighted = isSelected || isPlayingNow
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.width(126.dp).height(72.dp).clip(RoundedCornerShape(12.dp)).background(palette.surface30)) {
                FastVideoThumbnail(video.uriString, video.title, Modifier.fillMaxSize())
                if (isSelected) {
                    Box(modifier = Modifier.align(Alignment.TopStart).padding(5.dp).size(22.dp).clip(CircleShape).background(palette.accent), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = palette.onAccent, modifier = Modifier.size(14.dp))
                    }
                } else if (isWatched) {
                    Box(modifier = Modifier.align(Alignment.TopStart).padding(5.dp).clip(RoundedCornerShape(4.dp)).background(Color.Black.copy(alpha = 0.72f)).padding(horizontal = 4.dp, vertical = 1.dp)) {
                        Text("Watched", color = palette.accent, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Box(modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp).clip(RoundedCornerShape(5.dp)).background(Color.Black.copy(alpha = 0.72f)).padding(horizontal = 5.dp, vertical = 1.dp)) {
                    Text(formatDuration(video.durationMs), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(video.title, color = if (isPlayingNow) palette.accent else Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text("${if (video.width > 0) "${video.width}p • " else ""}${formatFileSize(video.sizeBytes)} • ${video.folderName}", color = Play8TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box {
                IconButton(onClick = { menuOpen = true }) { Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Play8TextSecondary) }
                VideoActionMenu(menuOpen, { menuOpen = false }, isFav, isWatched, onFavorite, onAddToPlaylist, onCreateCourse, onReminder, onMoveToVault, onConvert, onShare, onInfo, onToggleWatched, onDelete)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoGridCard(
    video: VideoItem,
    isFav: Boolean,
    isSelected: Boolean = false,
    isPlayingNow: Boolean = false,
    isWatched: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onMoveToVault: () -> Unit,
    onCreateCourse: () -> Unit,
    onReminder: () -> Unit,
    onConvert: () -> Unit = {},
    onShare: () -> Unit = {},
    onInfo: () -> Unit = {},
    onToggleWatched: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    val palette = LocalPlay8Palette.current
    var menuOpen by remember { mutableStateOf(false) }

    DarkCard(
        modifier = Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLongClick),
        highlighted = isSelected || isPlayingNow
    ) {
        Column(modifier = Modifier.padding(7.dp)) {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(10.dp)).background(palette.surface30)) {
                FastVideoThumbnail(video.uriString, video.title, Modifier.fillMaxSize())
                if (isSelected) {
                    Box(modifier = Modifier.align(Alignment.TopStart).padding(5.dp).size(22.dp).clip(CircleShape).background(palette.accent), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = palette.onAccent, modifier = Modifier.size(14.dp))
                    }
                } else if (isWatched) {
                    Box(modifier = Modifier.align(Alignment.TopStart).padding(5.dp).clip(RoundedCornerShape(4.dp)).background(Color.Black.copy(alpha = 0.72f)).padding(horizontal = 4.dp, vertical = 1.dp)) {
                        Text("Watched", color = palette.accent, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Box(modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp).clip(RoundedCornerShape(5.dp)).background(Color.Black.copy(alpha = 0.72f)).padding(horizontal = 5.dp, vertical = 1.dp)) {
                    Text(formatDuration(video.durationMs), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(video.title, color = if (isPlayingNow) palette.accent else Play8TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${formatFileSize(video.sizeBytes)} • ${video.folderName}", color = Play8TextSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box {
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Play8TextSecondary, modifier = Modifier.size(18.dp))
                    }
                    VideoActionMenu(menuOpen, { menuOpen = false }, isFav, isWatched, onFavorite, onAddToPlaylist, onCreateCourse, onReminder, onMoveToVault, onConvert, onShare, onInfo, onToggleWatched, onDelete)
                }
            }
        }
    }
}

@Composable
private fun VideoActionMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    isFav: Boolean,
    isWatched: Boolean,
    onFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onCreateCourse: () -> Unit,
    onReminder: () -> Unit,
    onMoveToVault: () -> Unit,
    onConvert: () -> Unit,
    onShare: () -> Unit,
    onInfo: () -> Unit,
    onToggleWatched: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss, modifier = Modifier.background(palette.surface30)) {
        DropdownMenuItem(leadingIcon = { Icon(if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = palette.accent, modifier = Modifier.size(18.dp)) }, text = { Text(if (isFav) "Unfavorite" else "Favorite", color = Play8TextPrimary) }, onClick = { onFavorite(); onDismiss() })
        DropdownMenuItem(leadingIcon = { Icon(Icons.Default.Add, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Add to Playlist", color = Play8TextPrimary) }, onClick = { onAddToPlaylist(); onDismiss() })
        DropdownMenuItem(leadingIcon = { Icon(Play8Icons.Course, null, tint = palette.accent, modifier = Modifier.size(18.dp)) }, text = { Text("Create Course", color = Play8TextPrimary) }, onClick = { onCreateCourse(); onDismiss() })
        DropdownMenuItem(leadingIcon = { Icon(Play8Icons.Bell, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Set Reminder", color = Play8TextPrimary) }, onClick = { onReminder(); onDismiss() })
        DropdownMenuItem(leadingIcon = { Icon(Icons.Default.Check, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text(if (isWatched) "Mark Unwatched" else "Mark Watched", color = Play8TextPrimary) }, onClick = { onToggleWatched(); onDismiss() })
        DropdownMenuItem(leadingIcon = { Icon(Play8Icons.Headphones, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Convert to Audio", color = Play8TextPrimary) }, onClick = { onConvert(); onDismiss() })
        DropdownMenuItem(leadingIcon = { Icon(Icons.Default.Lock, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Move to Vault", color = Play8TextPrimary) }, onClick = { onMoveToVault(); onDismiss() })
        DropdownMenuItem(leadingIcon = { Icon(Play8Icons.Info, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Info", color = Play8TextPrimary) }, onClick = { onInfo(); onDismiss() })
        DropdownMenuItem(leadingIcon = { Icon(Icons.Default.Share, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Share", color = Play8TextPrimary) }, onClick = { onShare(); onDismiss() })
        DropdownMenuItem(leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF5252), modifier = Modifier.size(18.dp)) }, text = { Text("Delete", color = Color(0xFFFF5252)) }, onClick = { onDelete(); onDismiss() })
    }
}

private fun shareVideo(context: android.content.Context, video: VideoItem) {
    runCatching {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "video/*"
            putExtra(Intent.EXTRA_STREAM, Uri.parse(video.uriString))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share video"))
    }
}
