package com.play8.videoplayer.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.play8.videoplayer.data.db.CourseEntity
import com.play8.videoplayer.data.db.PlaybackHistoryEntity
import com.play8.videoplayer.data.db.PlaylistEntity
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
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.components.VideoSkeletonRow
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel

@Composable
fun VideoTabScreen(
    viewModel: Play8ViewModel,
    hasStoragePermission: Boolean,
    onRequestPermission: () -> Unit,
    onPlayQueue: (List<VideoItem>, Int) -> Unit,
    onOpenFolder: (VideoFolder) -> Unit,
    onOpenPlaylist: (PlaylistEntity) -> Unit,
    onOpenCourse: (CourseEntity) -> Unit,
    onCreateCourseFor: (VideoItem) -> Unit,
    onScheduleReminderFor: (VideoItem) -> Unit
) {
    val palette = LocalPlay8Palette.current
    val videos by viewModel.videos.collectAsState()
    val folders by viewModel.folders.collectAsState()
    val history by viewModel.history.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val playlistItems by viewModel.playlistItems.collectAsState()
    val courses by viewModel.courses.collectAsState()
    val allLectures by viewModel.allLectures.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    val sortDirection by viewModel.sortDirection.collectAsState()
    val isGridMode by viewModel.isGridMode.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()

    var subTab by remember { mutableIntStateOf(0) } // 0=Video, 1=Folder, 2=Playlist
    var searchOpen by remember { mutableStateOf(false) }
    var sortMenuOpen by remember { mutableStateOf(false) }
    var playlistPickerVideo by remember { mutableStateOf<VideoItem?>(null) }
    var editPlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }

    val favSet = remember(favorites) { favorites.map { it.uriString }.toSet() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // 1. TOP BAR: Play8 logo + Search icon ONLY
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("PLAY", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.8).sp)
                Text("8", color = palette.accent, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            }
            GlassCircleButton(
                icon = if (searchOpen) Icons.Default.Close else Icons.Default.Search,
                contentDescription = "Search",
                active = searchOpen,
                size = 38.dp,
                onClick = { searchOpen = !searchOpen; if (!searchOpen) viewModel.setSearchQuery("") }
            )
        }

        if (searchOpen) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::setSearchQuery,
                placeholder = { Text("Search videos or folders…", color = Play8TextSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = Color(0x28FFFFFF),
                    focusedContainerColor = palette.surface30.copy(alpha = 0.6f),
                    unfocusedContainerColor = palette.surface30.copy(alpha = 0.4f),
                    focusedTextColor = Play8TextPrimary,
                    unfocusedTextColor = Play8TextPrimary
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 8.dp)
            )
        }

        if (!hasStoragePermission) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                DarkCard(modifier = Modifier.padding(28.dp), cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Allow Video Access", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("Play8 needs permission to load your videos and thumbnails.", color = Play8TextSecondary, fontSize = 13.sp)
                        Spacer(Modifier.height(16.dp))
                        AccentPill(text = "Allow Permission", onClick = onRequestPermission)
                    }
                }
            }
            return
        }

        // 2. HISTORY / CONTINUE WATCHING ROW
        if (history.isNotEmpty() && !searchOpen) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                items(history.take(12), key = { it.uriString }) { entry ->
                    HistoryThumbCard(entry = entry) {
                        val found = videos.firstOrNull { it.uriString == entry.uriString }
                        val idx = videos.indexOfFirst { it.uriString == entry.uriString }
                        if (idx >= 0) onPlayQueue(videos, idx)
                        else onPlayQueue(
                            listOf(found ?: VideoItem(entry.uriString.hashCode().toLong(), entry.title, entry.uriString, "", "Recent", "", entry.durationMs, 0L, 0, 0, entry.lastPlayedAt / 1000L, isNetworkStream = entry.isNetworkStream)),
                            0
                        )
                    }
                }
            }
        }

        // 3. SUB-TAB BAR: Video | Folder | Playlist  +  2 RIGHT ICONS (List/Grid, Sort)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                listOf("Video", "Folder", "Playlist").forEachIndexed { idx, label ->
                    val selected = subTab == idx
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { subTab = idx }.padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (selected) palette.accent else Play8TextSecondary,
                            fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) palette.accent else Color.Transparent)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box {
                    GlassCircleButton(
                        icon = Play8Icons.Sort,
                        contentDescription = "Sort",
                        size = 34.dp, iconSize = 18.dp,
                        onClick = { sortMenuOpen = true }
                    )
                    DropdownMenu(
                        expanded = sortMenuOpen,
                        onDismissRequest = { sortMenuOpen = false },
                        modifier = Modifier.background(palette.surface30)
                    ) {
                        SortOption.entries.forEach { opt ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "${opt.label}${if (sortOption == opt) " ✓" else ""}",
                                        color = if (sortOption == opt) palette.accent else Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                onClick = { viewModel.setSortOption(opt); sortMenuOpen = false }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Order: ${sortDirection.label}", color = palette.accent, fontWeight = FontWeight.Bold) },
                            onClick = { viewModel.toggleSortDirection(); sortMenuOpen = false }
                        )
                    }
                }
                GlassCircleButton(
                    icon = if (isGridMode) Play8Icons.ListView else Play8Icons.Grid,
                    contentDescription = "Toggle Grid/List",
                    size = 34.dp, iconSize = 18.dp,
                    onClick = { viewModel.toggleGridMode() }
                )
            }
        }

        // 4. CONTENT
        when (subTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 156.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isScanning && videos.isEmpty()) {
                        items(7) { VideoSkeletonRow() }
                    } else if (videos.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                                Text("No videos found.", color = Play8TextSecondary)
                            }
                        }
                    } else if (isGridMode) {
                        val rows = videos.withIndex().chunked(2)
                        items(rows) { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                pair.forEach { iv ->
                                    VideoGridCard(
                                        video = iv.value,
                                        modifier = Modifier.weight(1f),
                                        onPlay = { onPlayQueue(videos, iv.index) },
                                        onLongPress = { onCreateCourseFor(iv.value) }
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    } else {
                        itemsIndexed(videos, key = { _, v -> v.id }) { idx, video ->
                            Play8VideoRow(
                                video = video,
                                isFavorite = video.uriString in favSet,
                                onPlay = { onPlayQueue(videos, idx) },
                                onLongPress = { onCreateCourseFor(video) },
                                onToggleFavorite = { viewModel.toggleFavorite(video, video.uriString in favSet) },
                                onAddToPlaylist = { playlistPickerVideo = video },
                                onMoveToVault = { viewModel.moveToVault(video) },
                                onConvertAudio = { viewModel.convertVideoToAudio(video) },
                                onCreateCourse = { onCreateCourseFor(video) },
                                onRemind = { onScheduleReminderFor(video) }
                            )
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 156.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(folders, key = { it.path }) { folder ->
                        FolderRowCard(
                            folder = folder,
                            onClick = { onOpenFolder(folder) },
                            onHide = { viewModel.hideFolder(folder) }
                        )
                    }
                }
            }

            2 -> {
                var newPlDialog by remember { mutableStateOf(false) }
                LazyColumn(
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 156.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Dedicated Courses section
                    if (courses.isNotEmpty()) {
                        item {
                            Text("Courses (${courses.size})", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        items(courses, key = { it.id }) { course ->
                            val lects = allLectures.filter { it.courseId == course.id }
                            val done = lects.count { it.completed }
                            val progress = if (lects.isNotEmpty()) done.toFloat() / lects.size else 0f
                            DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenCourse(course) }) {
                                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    FastVideoThumbnail(
                                        uriString = course.sourceUri,
                                        contentDescription = course.title,
                                        modifier = Modifier.size(width = 88.dp, height = 56.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(course.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("$done / ${lects.size} lectures completed", color = Play8TextSecondary, fontSize = 11.sp)
                                        Spacer(Modifier.height(6.dp))
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
                                            color = palette.accent,
                                            trackColor = Color(0x33FFFFFF)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Playlists section (with Edit icon, NO always-visible Delete button!)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Playlists (${playlists.size})", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            AccentPill(text = "New", icon = Icons.Default.Add) { newPlDialog = true }
                        }
                    }

                    items(playlists, key = { it.id }) { pl ->
                        val itemsInPl = playlistItems.filter { it.playlistId == pl.id }
                        val firstThumb = itemsInPl.firstOrNull()?.uriString
                        DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenPlaylist(pl) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (firstThumb != null) {
                                    FastVideoThumbnail(
                                        uriString = firstThumb,
                                        contentDescription = pl.name,
                                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)).background(palette.accent.copy(alpha = 0.20f)),
                                        contentAlignment = Alignment.Center
                                    ) { Icon(Play8Icons.Serial, contentDescription = null, tint = palette.accent) }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pl.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text("${itemsInPl.size} video(s)", color = Play8TextSecondary, fontSize = 12.sp)
                                }
                                GlassCircleButton(
                                    icon = Icons.Default.Edit,
                                    contentDescription = "Edit playlist",
                                    size = 34.dp, iconSize = 16.dp,
                                    onClick = { editPlaylist = pl }
                                )
                            }
                        }
                    }

                    // Favorites section (FULL THUMBNAIL CARDS!)
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text("Favorites (${favorites.size})", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    }

                    items(favorites, key = { it.uriString }) { fav ->
                        val video = videos.firstOrNull { it.uriString == fav.uriString } ?: VideoItem(
                            fav.uriString.hashCode().toLong(), fav.title, fav.uriString, "",
                            fav.folderName, "", fav.durationMs, fav.sizeBytes, 0, 0, fav.addedAt / 1000L
                        )
                        Play8VideoRow(
                            video = video,
                            isFavorite = true,
                            onPlay = { onPlayQueue(listOf(video), 0) },
                            onLongPress = { onCreateCourseFor(video) },
                            onToggleFavorite = { viewModel.toggleFavorite(video, true) },
                            onAddToPlaylist = { playlistPickerVideo = video },
                            onMoveToVault = { viewModel.moveToVault(video) },
                            onConvertAudio = { viewModel.convertVideoToAudio(video) },
                            onCreateCourse = { onCreateCourseFor(video) },
                            onRemind = { onScheduleReminderFor(video) }
                        )
                    }
                }

                if (newPlDialog) {
                    var name by remember { mutableStateOf("") }
                    AlertDialog(
                        onDismissRequest = { newPlDialog = false },
                        containerColor = palette.surface30,
                        title = { Text("New Playlist", color = Color.White) },
                        text = { OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Playlist name") }, singleLine = true) },
                        confirmButton = { TextButton(onClick = { viewModel.createPlaylist(name); newPlDialog = false }) { Text("Create", color = palette.accent) } },
                        dismissButton = { TextButton(onClick = { newPlDialog = false }) { Text("Cancel", color = Play8TextSecondary) } }
                    )
                }
            }
        }
    }

    playlistPickerVideo?.let { v ->
        AlertDialog(
            onDismissRequest = { playlistPickerVideo = null },
            containerColor = palette.surface30,
            title = { Text("Add to Playlist", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    playlists.forEach { pl ->
                        FilterPill(text = pl.name, selected = false, modifier = Modifier.fillMaxWidth()) {
                            viewModel.addToPlaylist(pl.id, v)
                            playlistPickerVideo = null
                        }
                    }
                    if (playlists.isEmpty()) Text("Create a playlist first in the Playlist tab.", color = Play8TextSecondary, fontSize = 12.sp)
                }
            },
            confirmButton = { TextButton(onClick = { playlistPickerVideo = null }) { Text("Close", color = palette.accent) } }
        )
    }

    editPlaylist?.let { pl ->
        var newName by remember(pl.id) { mutableStateOf(pl.name) }
        AlertDialog(
            onDismissRequest = { editPlaylist = null },
            containerColor = palette.surface30,
            title = { Text("Edit Playlist", color = Color.White) },
            text = { OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Name") }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = { viewModel.renamePlaylist(pl.id, newName); editPlaylist = null }) { Text("Save", color = palette.accent) }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.deletePlaylist(pl); editPlaylist = null }) { Text("Delete", color = Color(0xFFFF5252)) }
            }
        )
    }
}

@Composable
private fun HistoryThumbCard(entry: PlaybackHistoryEntity, onClick: () -> Unit) {
    val palette = LocalPlay8Palette.current
    val p = if (entry.durationMs > 0L) (entry.positionMs.toFloat() / entry.durationMs).coerceIn(0f, 1f) else 0f
    Column(modifier = Modifier.width(126.dp).clickable { onClick() }) {
        Box(modifier = Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(10.dp))) {
            FastVideoThumbnail(entry.uriString, entry.title, Modifier.fillMaxSize())
            Box(
                modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp).clip(RoundedCornerShape(4.dp))
                    .background(Color(0xC8000000)).padding(horizontal = 4.dp, vertical = 1.dp)
            ) { Text(formatDuration(entry.positionMs), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
            LinearProgressIndicator(
                progress = { p },
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.5.dp),
                color = palette.accent, trackColor = Color(0x44FFFFFF)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(entry.title, color = Play8TextPrimary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Play8VideoRow(
    video: VideoItem,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onLongPress: () -> Unit = {},
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onMoveToVault: () -> Unit,
    onConvertAudio: () -> Unit,
    onCreateCourse: () -> Unit,
    onRemind: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onPlay, onLongClick = onLongPress)
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(width = 112.dp, height = 64.dp).clip(RoundedCornerShape(10.dp))) {
            FastVideoThumbnail(video.uriString, video.title, Modifier.fillMaxSize())
            if (video.durationMs > 0L) {
                Box(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp).clip(RoundedCornerShape(4.dp))
                        .background(Color(0xC8000000)).padding(horizontal = 5.dp, vertical = 1.dp)
                ) { Text(formatDuration(video.durationMs), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(video.title, color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            val res = if (video.height > 0) "${video.height}p | " else ""
            Text("$res${formatFileSize(video.sizeBytes)}", color = Play8TextSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Play8Icons.Folder, contentDescription = null, tint = palette.accent, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text(video.folderName, color = Play8TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Box {
            Icon(
                Icons.Default.MoreVert, contentDescription = "More", tint = Play8TextSecondary,
                modifier = Modifier.size(34.dp).clickable { menuOpen = true }.padding(6.dp)
            )
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }, modifier = Modifier.background(palette.surface30)) {
                DropdownMenuItem(
                    text = { Text(if (isFavorite) "Remove Favorite" else "Favorite", color = Color.White) },
                    leadingIcon = { Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = palette.accent) },
                    onClick = { menuOpen = false; onToggleFavorite() }
                )
                DropdownMenuItem(
                    text = { Text("Add to Playlist", color = Color.White) },
                    onClick = { menuOpen = false; onAddToPlaylist() }
                )
                DropdownMenuItem(
                    text = { Text("Convert to Audio (M4A)", color = Color.White) },
                    onClick = { menuOpen = false; onConvertAudio() }
                )
                DropdownMenuItem(
                    text = { Text("Create Course / Chapters", color = palette.accent, fontWeight = FontWeight.Bold) },
                    onClick = { menuOpen = false; onCreateCourse() }
                )
                DropdownMenuItem(
                    text = { Text("Set Watch Reminder / Alarm", color = Color.White) },
                    onClick = { menuOpen = false; onRemind() }
                )
                DropdownMenuItem(
                    text = { Text("Move to Private Vault", color = Color.White) },
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = palette.accent) },
                    onClick = { menuOpen = false; onMoveToVault() }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun VideoGridCard(video: VideoItem, modifier: Modifier, onPlay: () -> Unit, onLongPress: () -> Unit) {
    Column(modifier = modifier.clip(RoundedCornerShape(12.dp)).combinedClickable(onClick = onPlay, onLongClick = onLongPress)) {
        Box(modifier = Modifier.fillMaxWidth().height(104.dp).clip(RoundedCornerShape(12.dp))) {
            FastVideoThumbnail(video.uriString, video.title, Modifier.fillMaxSize())
            if (video.durationMs > 0L) {
                Box(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp).clip(RoundedCornerShape(5.dp))
                        .background(Color(0xC8000000)).padding(horizontal = 5.dp, vertical = 1.dp)
                ) { Text(formatDuration(video.durationMs), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(video.title, color = Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("${formatFileSize(video.sizeBytes)} • ${video.folderName}", color = Play8TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun FolderRowCard(folder: VideoFolder, onClick: () -> Unit, onHide: () -> Unit) {
    val palette = LocalPlay8Palette.current
    var menuOpen by remember { mutableStateOf(false) }
    DarkCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(palette.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) { Icon(Play8Icons.Folder, contentDescription = null, tint = palette.accent, modifier = Modifier.size(24.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(folder.name, color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("${folder.count} videos • ${formatFileSize(folder.totalSizeBytes)}", color = Play8TextSecondary, fontSize = 12.sp)
            }
            Box {
                Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = Play8TextSecondary, modifier = Modifier.clickable { menuOpen = true }.padding(6.dp))
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }, modifier = Modifier.background(palette.surface30)) {
                    DropdownMenuItem(text = { Text("Hide Folder", color = Color.White) }, onClick = { menuOpen = false; onHide() })
                }
            }
        }
    }
}
