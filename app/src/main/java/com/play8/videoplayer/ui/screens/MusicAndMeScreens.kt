package com.play8.videoplayer.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.play8.videoplayer.data.db.AudioPlaylistEntity
import com.play8.videoplayer.data.model.AudioGroupKind
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.ui.components.AlbumTrackCard
import com.play8.videoplayer.ui.components.AudioArtworkThumb
import com.play8.videoplayer.ui.components.DarkCard
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.MediaInfoDialog
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8Danger
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicTabScreen(
    viewModel: Play8ViewModel,
    onPlayAudioQueue: (List<VideoItem>, Int) -> Unit,
    onOpenAudioPlaylist: (AudioPlaylistEntity) -> Unit,
    onOpenAudioGroup: (AudioGroupKind, String, String) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalPlay8Palette.current
    val audioFiles by viewModel.audioFiles.collectAsState()
    val converted by viewModel.convertedAudio.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val audioPlaylists by viewModel.audioPlaylists.collectAsState()
    val audioPlaylistItems by viewModel.audioPlaylistItems.collectAsState()
    val artworkMap by viewModel.audioArtworkMap.collectAsState()
    val currentVideo by viewModel.currentVideo.collectAsState()
    val subTab by viewModel.musicSubTab.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()

    val convertedItems = remember(converted) { converted.map { viewModel.convertedToVideoItem(it) } }
    val allTracks = remember(audioFiles, convertedItems) { (convertedItems + audioFiles).distinctBy { it.uriString } }
    val favUris = remember(favorites) { favorites.map { it.uriString }.toSet() }

    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var sortAsc by remember { mutableStateOf(false) }
    var newPlaylistDialog by remember { mutableStateOf(false) }
    var renamePlaylistTarget by remember { mutableStateOf<AudioPlaylistEntity?>(null) }
    var coverPlaylistId by remember { mutableStateOf<Long?>(null) }
    var addToPlTarget by remember { mutableStateOf<VideoItem?>(null) }
    var infoTarget by remember { mutableStateOf<VideoItem?>(null) }
    var artTargetUri by remember { mutableStateOf<String?>(null) }

    val ptrState = rememberPullToRefreshState()
    if (ptrState.isRefreshing) {
        LaunchedEffect(true) {
            viewModel.refreshMedia()
            kotlinx.coroutines.delay(4500L)
            if (ptrState.isRefreshing) ptrState.endRefresh()
        }
    }
    LaunchedEffect(isScanning) {
        if (!isScanning && ptrState.isRefreshing) ptrState.endRefresh()
    }

    val artPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val t = artTargetUri
        if (uri != null && t != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            viewModel.setAudioArtwork(t, uri.toString())
            Toast.makeText(context, "Artwork updated", Toast.LENGTH_SHORT).show()
        }
        artTargetUri = null
    }

    val plCoverPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val pid = coverPlaylistId
        if (uri != null && pid != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            viewModel.updateAudioPlaylistCover(pid, uri.toString())
        }
        coverPlaylistId = null
    }

    val filtered = remember(allTracks, searchQuery, sortAsc) {
        val f = if (searchQuery.isBlank()) allTracks
        else allTracks.filter {
            it.title.contains(searchQuery, true) ||
                it.artistName.contains(searchQuery, true) ||
                it.albumName.contains(searchQuery, true)
        }
        if (sortAsc) f.sortedBy { it.title.lowercase() } else f
    }

    Box(modifier = Modifier.fillMaxSize().nestedScroll(ptrState.nestedScrollConnection)) {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (searchOpen) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search songs, artists…") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        trailingIcon = {
                            IconButton(onClick = { searchQuery = ""; searchOpen = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Play8TextPrimary)
                            }
                        }
                    )
                } else {
                    Text("Music", color = Play8TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                    GlassCircleButton(Icons.Default.Search, "Search", size = 38.dp, iconSize = 18.dp) { searchOpen = true }
                }
            }

            // Sub-tabs remembered in ViewModel so Back returns to the exact category!
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("All", "Playlist", "Folder", "Album", "Artist").forEachIndexed { idx, label ->
                    val sel = subTab == idx
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { viewModel.setMusicSubTab(idx) }) {
                        Text(label, color = if (sel) palette.accent else Play8TextSecondary, fontSize = 14.sp, fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.SemiBold)
                        Spacer(Modifier.height(3.dp))
                        Box(modifier = Modifier.width(if (sel) 22.dp else 0.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(palette.accent))
                    }
                }
            }

            when (subTab) {
                0 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).clickable {
                                if (filtered.isNotEmpty()) onPlayAudioQueue(filtered.shuffled(), 0)
                            },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(palette.accent), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.PlayArrow, null, tint = palette.onAccent, modifier = Modifier.size(18.dp))
                            }
                            Text("Shuffle all (${filtered.size})", color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        GlassCircleButton(Play8Icons.Sort, "Sort", active = sortAsc, size = 34.dp, iconSize = 17.dp) { sortAsc = !sortAsc }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 148.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        if (filtered.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 56.dp), contentAlignment = Alignment.Center) {
                                    Text("No local audio files found yet.\nPull down to refresh or convert any video!", color = Play8TextSecondary, textAlign = TextAlign.Center)
                                }
                            }
                        } else {
                            itemsIndexed(filtered, key = { _, a -> a.uriString }) { idx, track ->
                                val isActive = currentVideo?.uriString == track.uriString
                                val artUri = artworkMap[track.uriString] ?: track.albumArtUri
                                val isFav = track.uriString in favUris
                                var menuOpen by remember { mutableStateOf(false) }

                                AlbumTrackCard(
                                    title = track.title,
                                    subtitle = "${track.artistName.ifBlank { track.folderName }} • ${formatDuration(track.durationMs)}",
                                    artUri = artUri,
                                    highlighted = isActive,
                                    onClick = { onPlayAudioQueue(filtered, idx) },
                                    onMoreClick = { menuOpen = true },
                                    menuContent = {
                                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }, modifier = Modifier.background(palette.surface30)) {
                                            DropdownMenuItem(leadingIcon = { Icon(Play8Icons.SkipNext, null, tint = palette.accent, modifier = Modifier.size(18.dp)) }, text = { Text("Play Next", color = Play8TextPrimary) }, onClick = { viewModel.enqueuePlayNext(track); menuOpen = false })
                                            DropdownMenuItem(leadingIcon = { Icon(Play8Icons.Queue, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Add to Queue", color = Play8TextPrimary) }, onClick = { viewModel.enqueueAddToEnd(track); menuOpen = false })
                                            DropdownMenuItem(leadingIcon = { Icon(if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = palette.accent, modifier = Modifier.size(18.dp)) }, text = { Text(if (isFav) "Unfavorite" else "Favorite", color = Play8TextPrimary) }, onClick = { viewModel.toggleFavorite(track, isFav); menuOpen = false })
                                            DropdownMenuItem(leadingIcon = { Icon(Play8Icons.ImageArt, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Set Cover / GIF", color = Play8TextPrimary) }, onClick = { artTargetUri = track.uriString; artPicker.launch(arrayOf("image/*")); menuOpen = false })
                                            DropdownMenuItem(leadingIcon = { Icon(Icons.Default.Add, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Add to Playlist", color = Play8TextPrimary) }, onClick = { addToPlTarget = track; menuOpen = false })
                                            DropdownMenuItem(leadingIcon = { Icon(Play8Icons.Info, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Info", color = Play8TextPrimary) }, onClick = { infoTarget = track; menuOpen = false })
                                            DropdownMenuItem(leadingIcon = { Icon(Icons.Default.Share, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Share", color = Play8TextPrimary) }, onClick = { shareAudio(context, track); menuOpen = false })
                                            DropdownMenuItem(leadingIcon = { Icon(Icons.Default.Delete, null, tint = Play8Danger, modifier = Modifier.size(18.dp)) }, text = { Text("Delete", color = Play8Danger) }, onClick = { viewModel.requestDeleteVideos(listOf(track)); menuOpen = false })
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // Playlists with Cover Art + 3-dot Menu (Rename / Change Cover / Delete)
                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 148.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Music & Stories Playlists", color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                GlassCircleButton(Icons.Default.Add, "New Playlist", active = true, size = 34.dp, iconSize = 17.dp) { newPlaylistDialog = true }
                            }
                        }
                        if (audioPlaylists.isEmpty()) {
                            item { Text("Create playlists for music, podcasts, or stories with sleep timer.", color = Play8TextSecondary, fontSize = 13.sp) }
                        } else {
                            items(audioPlaylists, key = { it.id }) { pl ->
                                val cnt = audioPlaylistItems.count { it.playlistId == pl.id }
                                var moreOpen by remember { mutableStateOf(false) }
                                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenAudioPlaylist(pl) }) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (!pl.coverUri.isNullOrBlank()) {
                                            AsyncImage(model = pl.coverUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(11.dp)))
                                        } else {
                                            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(11.dp)).background(palette.accent.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                                                Icon(if (pl.isStoryCollection) Play8Icons.Headphones else Play8Icons.MusicTab, null, tint = palette.accent, modifier = Modifier.size(22.dp))
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(pl.name, color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            Text("${if (pl.isStoryCollection) "Stories • " else ""}$cnt tracks", color = Play8TextSecondary, fontSize = 11.sp)
                                        }
                                        Box {
                                            IconButton(onClick = { moreOpen = true }) { Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Play8TextPrimary) }
                                            DropdownMenu(expanded = moreOpen, onDismissRequest = { moreOpen = false }, modifier = Modifier.background(palette.surface30)) {
                                                DropdownMenuItem(leadingIcon = { Icon(Icons.Default.Edit, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Rename", color = Play8TextPrimary) }, onClick = { moreOpen = false; renamePlaylistTarget = pl })
                                                DropdownMenuItem(leadingIcon = { Icon(Play8Icons.ImageArt, null, tint = palette.accent, modifier = Modifier.size(18.dp)) }, text = { Text("Change Cover", color = Play8TextPrimary) }, onClick = { moreOpen = false; coverPlaylistId = pl.id; plCoverPicker.launch(arrayOf("image/*")) })
                                                DropdownMenuItem(leadingIcon = { Icon(Icons.Default.Delete, null, tint = Play8Danger, modifier = Modifier.size(18.dp)) }, text = { Text("Delete", color = Play8Danger) }, onClick = { moreOpen = false; viewModel.deleteAudioPlaylist(pl) })
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Folder / Album / Artist groups — TAP OPENS DETAIL SONG LIST FIRST!
                2, 3, 4 -> {
                    val kind = when (subTab) {
                        2 -> AudioGroupKind.FOLDER
                        3 -> AudioGroupKind.ALBUM
                        else -> AudioGroupKind.ARTIST
                    }
                    val grouped = remember(allTracks, kind) {
                        when (kind) {
                            AudioGroupKind.FOLDER -> allTracks.groupBy { it.folderPath.substringAfterLast('/') }
                            AudioGroupKind.ALBUM -> allTracks.groupBy { it.albumName.ifBlank { "Unknown Album" } }
                            AudioGroupKind.ARTIST -> allTracks.groupBy { it.artistName.ifBlank { "Unknown Artist" } }
                        }.entries.sortedBy { it.key.lowercase() }
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 148.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items(grouped, key = { it.key }) { (name, tracks) ->
                            val firstArt = tracks.firstNotNullOfOrNull { artworkMap[it.uriString] ?: it.albumArtUri }
                            DarkCard(modifier = Modifier.fillMaxWidth(), onClick = {
                                onOpenAudioGroup(kind, name, name)
                            }) {
                                Row(modifier = Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                                    AudioArtworkThumb(firstArt, Modifier.size(52.dp), 11.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(name, color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${tracks.size} tracks", color = Play8TextSecondary, fontSize = 12.sp)
                                    }
                                    Text("›", color = Play8TextSecondary, fontSize = 24.sp, modifier = Modifier.padding(end = 6.dp))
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

    if (newPlaylistDialog) {
        var name by remember { mutableStateOf("") }
        var isStory by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { newPlaylistDialog = false },
            containerColor = palette.surface30,
            title = { Text("New Music Playlist", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Name") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { isStory = !isStory }) {
                        Checkbox(checked = isStory, onCheckedChange = { isStory = it })
                        Text("Stories / Podcast collection", color = Play8TextSecondary, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { viewModel.createAudioPlaylist(name, isStory); newPlaylistDialog = false }) { Text("Create", color = palette.accent, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton(onClick = { newPlaylistDialog = false }) { Text("Cancel", color = Play8TextSecondary) } }
        )
    }

    renamePlaylistTarget?.let { p ->
        var newName by remember(p.id) { mutableStateOf(p.name) }
        AlertDialog(
            onDismissRequest = { renamePlaylistTarget = null },
            containerColor = palette.surface30,
            title = { Text("Rename Playlist", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = { OutlinedTextField(value = newName, onValueChange = { newName = it }, singleLine = true) },
            confirmButton = { TextButton(onClick = { viewModel.renameAudioPlaylist(p.id, newName); renamePlaylistTarget = null }) { Text("Save", color = palette.accent, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton(onClick = { renamePlaylistTarget = null }) { Text("Cancel", color = Play8TextSecondary) } }
        )
    }

    addToPlTarget?.let { track ->
        AlertDialog(
            onDismissRequest = { addToPlTarget = null },
            containerColor = palette.surface30,
            title = { Text("Add to Audio Playlist", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    audioPlaylists.forEach { pl ->
                        FilterPill(pl.name, selected = false, modifier = Modifier.fillMaxWidth()) {
                            viewModel.addToAudioPlaylist(pl.id, track); addToPlTarget = null
                        }
                    }
                    if (audioPlaylists.isEmpty()) Text("Create a Music playlist first.", color = Play8TextSecondary)
                }
            },
            confirmButton = { TextButton(onClick = { addToPlTarget = null }) { Text("Close", color = palette.accent) } }
        )
    }

    infoTarget?.let { t -> MediaInfoDialog(video = t, onDismiss = { infoTarget = null }) }
}

// Dedicated Album / Folder / Artist Detail Page — shows FULL song list before playing!
@Composable
fun AudioGroupDetailScreen(
    kind: AudioGroupKind,
    title: String,
    key: String,
    viewModel: Play8ViewModel,
    onPlayAudioQueue: (List<VideoItem>, Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalPlay8Palette.current
    val audioFiles by viewModel.audioFiles.collectAsState()
    val converted by viewModel.convertedAudio.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val artworkMap by viewModel.audioArtworkMap.collectAsState()
    val currentVideo by viewModel.currentVideo.collectAsState()

    val convertedItems = remember(converted) { converted.map { viewModel.convertedToVideoItem(it) } }
    val allTracks = remember(audioFiles, convertedItems) { (convertedItems + audioFiles).distinctBy { it.uriString } }
    val favUris = remember(favorites) { favorites.map { it.uriString }.toSet() }

    val tracks = remember(allTracks, kind, key) {
        allTracks.filter {
            when (kind) {
                AudioGroupKind.FOLDER -> it.folderPath.substringAfterLast('/') == key
                AudioGroupKind.ALBUM -> it.albumName.ifBlank { "Unknown Album" } == key
                AudioGroupKind.ARTIST -> it.artistName.ifBlank { "Unknown Artist" } == key
            }
        }
    }
    var infoTarget by remember { mutableStateOf<VideoItem?>(null) }

    BackHandler { onBack() }

    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircleButton(Icons.Default.ArrowBack, "Back", size = 38.dp) { onBack() }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Play8TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${kind.label} • ${tracks.size} tracks", color = Play8TextSecondary, fontSize = 12.sp)
            }
            if (tracks.isNotEmpty()) {
                FilterPill("Play All", selected = true) { onPlayAudioQueue(tracks, 0) }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            itemsIndexed(tracks, key = { _, a -> a.uriString }) { idx, track ->
                val isActive = currentVideo?.uriString == track.uriString
                val isFav = track.uriString in favUris
                var menuOpen by remember { mutableStateOf(false) }

                AlbumTrackCard(
                    title = track.title,
                    subtitle = "${track.artistName.ifBlank { track.folderName }} • ${formatDuration(track.durationMs)}",
                    artUri = artworkMap[track.uriString] ?: track.albumArtUri,
                    highlighted = isActive,
                    onClick = { onPlayAudioQueue(tracks, idx) },
                    onMoreClick = { menuOpen = true },
                    menuContent = {
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }, modifier = Modifier.background(palette.surface30)) {
                            DropdownMenuItem(leadingIcon = { Icon(Play8Icons.SkipNext, null, tint = palette.accent, modifier = Modifier.size(18.dp)) }, text = { Text("Play Next", color = Play8TextPrimary) }, onClick = { viewModel.enqueuePlayNext(track); menuOpen = false })
                            DropdownMenuItem(leadingIcon = { Icon(Play8Icons.Queue, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Add to Queue", color = Play8TextPrimary) }, onClick = { viewModel.enqueueAddToEnd(track); menuOpen = false })
                            DropdownMenuItem(leadingIcon = { Icon(if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = palette.accent, modifier = Modifier.size(18.dp)) }, text = { Text(if (isFav) "Unfavorite" else "Favorite", color = Play8TextPrimary) }, onClick = { viewModel.toggleFavorite(track, isFav); menuOpen = false })
                            DropdownMenuItem(leadingIcon = { Icon(Play8Icons.Info, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Info", color = Play8TextPrimary) }, onClick = { infoTarget = track; menuOpen = false })
                            DropdownMenuItem(leadingIcon = { Icon(Icons.Default.Share, null, tint = Play8TextPrimary, modifier = Modifier.size(18.dp)) }, text = { Text("Share", color = Play8TextPrimary) }, onClick = { shareAudio(context, track); menuOpen = false })
                        }
                    }
                )
            }
        }
    }

    infoTarget?.let { t -> MediaInfoDialog(video = t, onDismiss = { infoTarget = null }) }
}

private fun shareAudio(context: android.content.Context, track: VideoItem) {
    runCatching {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "audio/*"
            putExtra(Intent.EXTRA_STREAM, Uri.parse(track.uriString))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share audio"))
    }
}

@Composable
fun MeTabScreen(
    onOpenVault: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenThemeStudio: () -> Unit,
    onOpenStream: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp)
    ) {
        Text("Me", color = Play8TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(vertical = 12.dp))

        Text("Tools & Features", color = Play8TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
        val gridTools: List<Triple<String, androidx.compose.ui.graphics.vector.ImageVector, () -> Unit>> = listOf(
            Triple("Audio\nConverter", Play8Icons.Headphones, onOpenConverter),
            Triple("Private\nVault", Icons.Default.Lock, onOpenVault),
            Triple("Watch\nHistory", Play8Icons.Timer, onOpenHistory),
            Triple("Theme\nStudio", Play8Icons.Palette, onOpenThemeStudio),
            Triple("Network\nStream", Play8Icons.Link, onOpenStream),
            Triple("Equalizer", Play8Icons.Equalizer, onOpenEqualizer)
        )
        gridTools.chunked(3).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { (label, icon, action) ->
                    DarkCard(modifier = Modifier.weight(1f), cornerRadius = 16.dp, onClick = action) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(CircleShape).background(palette.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = label, tint = palette.accent, modifier = Modifier.size(22.dp))
                            }
                            Text(label, color = Play8TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 14.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text("General", color = Play8TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))

        val openRepo: () -> Unit = {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/himelx1/Play8")))
            }
        }
        val listRows: List<Triple<String, androidx.compose.ui.graphics.vector.ImageVector, () -> Unit>> = listOf(
            Triple("Settings", Icons.Default.Settings, onOpenSettings),
            Triple("About Play8", Icons.Default.Info, onOpenAbout),
            Triple("Follow Us", Icons.Default.Share, openRepo)
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listRows.forEach { (label, icon, action) ->
                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = action) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, contentDescription = label, tint = palette.accent, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(14.dp))
                        Text(label, color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("›", color = Play8TextSecondary, fontSize = 22.sp)
                    }
                }
            }
        }
    }
}
