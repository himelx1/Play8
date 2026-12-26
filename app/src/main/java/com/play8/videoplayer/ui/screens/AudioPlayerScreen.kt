package com.play8.videoplayer.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.play8.videoplayer.data.model.PlayMode
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.ui.components.AudioArtworkThumb
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel

@Composable
fun AudioPlayerScreen(
    viewModel: Play8ViewModel,
    onSwitchToVideo: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalPlay8Palette.current
    val current by viewModel.currentVideo.collectAsState()
    val queue by viewModel.queue.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val pos by viewModel.positionMs.collectAsState()
    val dur by viewModel.durationMs.collectAsState()
    val playMode by viewModel.playMode.collectAsState()
    val sleepMin by viewModel.sleepRemainingMin.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val artworkMap by viewModel.audioArtworkMap.collectAsState()
    val activePreset by viewModel.activeEqPreset.collectAsState()

    var scrubbing by remember { mutableStateOf(false) }
    var scrubPos by remember { mutableLongStateOf(0L) }
    var sleepDialog by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }

    val customArtUri = current?.let { artworkMap[it.uriString] ?: it.albumArtUri }
    val isFav = current?.let { c -> favorites.any { it.uriString == c.uriString } } ?: false
    val safeDur = dur.coerceAtLeast(1L)
    val displayPos = if (scrubbing) scrubPos else pos

    val artPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && current != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            viewModel.setAudioArtwork(current!!.uriString, uri.toString())
        }
    }

    BackHandler {
        if (showQueueSheet) showQueueSheet = false
        else onBack()
    }

    val modeIcon = when (playMode) {
        PlayMode.SERIAL -> Play8Icons.Serial
        PlayMode.SHUFFLE -> Play8Icons.Shuffle
        PlayMode.LOOP_ONE -> Play8Icons.Repeat
        PlayMode.STOP_AFTER -> Play8Icons.StopAfter
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.accent.copy(alpha = 0.24f), palette.bg60, palette.bg60)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                GlassCircleButton(Icons.Default.ArrowBack, "Back", size = 40.dp) { onBack() }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(current?.title ?: "Audio", color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(current?.folderName ?: "", color = Play8TextSecondary, fontSize = 11.sp, maxLines = 1)
                }
                if (current?.isAudio == true) {
                    GlassCircleButton(Play8Icons.ImageArt, "Pick Image/GIF", size = 40.dp) { artPicker.launch(arrayOf("image/*")) }
                } else {
                    FilterPill("Video", selected = true) { onSwitchToVideo() }
                }
            }

            Spacer(Modifier.weight(1f))

            // Artwork Card (supports animated GIF!)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(30.dp))
                    .background(palette.surface30)
                    .border(1.5.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(30.dp))
                    .clickable { artPicker.launch(arrayOf("image/*")) },
                contentAlignment = Alignment.Center
            ) {
                if (!customArtUri.isNullOrBlank()) {
                    AsyncImage(model = customArtUri, contentDescription = "Cover Art", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Play8Icons.Headphones, contentDescription = null, tint = palette.accent, modifier = Modifier.size(96.dp))
                }
                Box(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp).clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.6f)).padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(activePreset.label, color = palette.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.weight(1f))

            // Icon Action Row (PLAYit style: Favorite, Equalizer/Effects, Timer, Queue)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                GlassCircleButton(
                    if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    "Favorite", active = isFav, size = 44.dp
                ) { current?.let { viewModel.toggleFavorite(it, isFav) } }
                GlassCircleButton(Play8Icons.Equalizer, "Effects", active = activePreset.name != "FLAT", size = 44.dp) { onOpenEqualizer() }
                GlassCircleButton(Play8Icons.Timer, "Timer", active = sleepMin > 0, size = 44.dp) { sleepDialog = true }
                GlassCircleButton(Play8Icons.Queue, "Queue", active = showQueueSheet, size = 44.dp) { showQueueSheet = true }
            }

            Spacer(Modifier.height(14.dp))

            // Seek Bar
            Slider(
                value = (displayPos.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f),
                onValueChange = { scrubbing = true; scrubPos = (it * safeDur).toLong() },
                onValueChangeFinished = { viewModel.seekTo(scrubPos); scrubbing = false },
                colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent, inactiveTrackColor = Color.White.copy(alpha = 0.22f))
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatDuration(displayPos), color = Play8TextSecondary, fontSize = 12.sp)
                Text(formatDuration(safeDur), color = Play8TextSecondary, fontSize = 12.sp)
            }

            Spacer(Modifier.height(16.dp))

            // Bottom Transport Row (icon-only cycling PlayMode button — NO text labels!)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                GlassCircleButton(modeIcon, "Play Mode", active = playMode != PlayMode.SERIAL, size = 44.dp) { viewModel.cyclePlayMode() }
                GlassCircleButton(Play8Icons.SkipPrev, "Prev", size = 50.dp) { viewModel.playPrevious() }
                Box(
                    modifier = Modifier.size(68.dp).clip(CircleShape).background(palette.accent).clickable { viewModel.togglePlayPause() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(if (isPlaying) Play8Icons.Pause else Icons.Default.PlayArrow, contentDescription = null, tint = palette.onAccent, modifier = Modifier.size(34.dp))
                }
                GlassCircleButton(Play8Icons.SkipNext, "Next", size = 50.dp) { viewModel.playNext() }
                GlassCircleButton(Play8Icons.FastForward, "+10s", size = 44.dp) { viewModel.skipBy(10_000L) }
            }
            Spacer(Modifier.height(12.dp))
        }

        // Slide-up Queue Sheet (1000543679.png style!)
        AnimatedVisibility(
            visible = showQueueSheet,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(palette.surface30.copy(alpha = 0.98f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .padding(16.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${queue.size} tracks", color = Play8TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    GlassCircleButton(Icons.Default.Close, "Close", size = 34.dp, iconSize = 16.dp) { showQueueSheet = false }
                }
                Spacer(Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(queue) { idx, track ->
                        val active = idx == currentIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) palette.accent.copy(alpha = 0.16f) else Color.Transparent)
                                .clickable { viewModel.playQueue(queue, idx) }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AudioArtworkThumb(artworkMap[track.uriString] ?: track.albumArtUri, Modifier.size(40.dp), 10.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.title, color = if (active) palette.accent else Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(track.folderName, color = Play8TextSecondary, fontSize = 11.sp, maxLines = 1)
                            }
                            Text(formatDuration(track.durationMs), color = Play8TextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    if (sleepDialog) {
        AlertDialog(
            onDismissRequest = { sleepDialog = false },
            containerColor = palette.surface30,
            title = { Text("Sleep Timer", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 15, 30, 45, 60, 90).forEach { m ->
                        FilterPill(if (m == 0) "Off" else "$m min", selected = sleepMin == m, modifier = Modifier.fillMaxWidth()) {
                            viewModel.setSleepTimer(m); sleepDialog = false
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { sleepDialog = false }) { Text("Done", color = palette.accent) } }
        )
    }
}
