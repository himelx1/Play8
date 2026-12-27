package com.play8.videoplayer.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    val playbackPitch by viewModel.playbackPitch.collectAsState()
    val lyrics by viewModel.currentLyrics.collectAsState()
    val visualizerEnabled by viewModel.visualizerEnabled.collectAsState()
    val crossfadeMs by viewModel.crossfadeMs.collectAsState()

    var scrubbing by remember { mutableStateOf(false) }
    var scrubPos by remember { mutableLongStateOf(0L) }
    var sleepDialog by remember { mutableStateOf(false) }
    var speedDialog by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(false) }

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

    val lrcPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            viewModel.importLyricsUri(uri)
            showLyrics = true
        }
    }

    BackHandler {
        when {
            showQueueSheet -> showQueueSheet = false
            showLyrics -> showLyrics = false
            else -> onBack()
        }
    }

    val modeIcon = when (playMode) {
        PlayMode.SERIAL -> Play8Icons.Serial
        PlayMode.SHUFFLE -> Play8Icons.Shuffle
        PlayMode.LOOP_ONE -> Play8Icons.Repeat
        PlayMode.STOP_AFTER -> Play8Icons.StopAfter
    }

    // Smart Dynamic Background Tint derived from track title/index + theme accent
    val tintColor = remember(current?.uriString, palette.accent10) {
        val hash = (current?.title?.hashCode() ?: 0) and 0xFF
        when (hash % 4) {
            0 -> palette.accent
            1 -> Color(0xFF4F46E5)
            2 -> Color(0xFF0EA5E9)
            else -> Color(0xFFD97706)
        }
    }

    val transition = rememberInfiniteTransition(label = "viz")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val vizIntensity by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(360),
        label = "vizIntensity"
    )
    val queue by viewModel.queue.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val nextTrack = queue.getOrNull(currentIndex + 1)

    val activeLyricIndex = remember(lyrics, displayPos) {
        if (lyrics.isEmpty()) -1 else lyrics.indexOfLast { it.timestampMs <= displayPos }.coerceAtLeast(0)
    }
    val lyricListState = rememberLazyListState()
    LaunchedEffect(activeLyricIndex, showLyrics) {
        if (showLyrics && activeLyricIndex >= 0) {
            runCatching { lyricListState.animateScrollToItem(activeLyricIndex) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(tintColor.copy(alpha = if (palette.isLight) 0.18f else 0.30f), palette.bg60),
                    radius = 950f
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                GlassCircleButton(Icons.Default.ArrowBack, "Back", size = 40.dp) { onBack() }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(current?.title ?: "Audio", color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(current?.artistName?.ifBlank { current?.folderName ?: "" } ?: "", color = Play8TextSecondary, fontSize = 11.sp, maxLines = 1)
                }
                if (current?.isAudio == true) {
                    GlassCircleButton(Play8Icons.ImageArt, "Cover/GIF", size = 40.dp) { artPicker.launch(arrayOf("image/*")) }
                } else {
                    FilterPill("Video", selected = true) { onSwitchToVideo() }
                }
            }

            Spacer(Modifier.weight(1f))

            if (showLyrics) {
                // Synced Lyrics (.lrc) Panel
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(palette.surface30.copy(alpha = 0.72f))
                        .border(1.dp, palette.borderSubtle, RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    if (lyrics.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Play8Icons.Lyrics, null, tint = palette.accent, modifier = Modifier.size(40.dp))
                            Text("No .lrc lyrics loaded", color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            FilterPill("Load .lrc File", selected = true) { lrcPicker.launch(arrayOf("*/*")) }
                        }
                    } else {
                        LazyColumn(
                            state = lyricListState,
                            contentPadding = PaddingValues(vertical = 110.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(lyrics) { idx, line ->
                                val active = idx == activeLyricIndex
                                Text(
                                    line.text,
                                    color = if (active) palette.accent else Play8TextSecondary.copy(alpha = 0.65f),
                                    fontSize = if (active) 18.sp else 14.sp,
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.seekTo(line.timestampMs) }
                                        .padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Album Art + Real-Time Visualizer Ring!
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    if (visualizerEnabled) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val baseRadius = size.minDimension * 0.42f
                            val bars = 48
                            for (i in 0 until bars) {
                                val angle = (2.0 * PI * i / bars).toFloat()
                                val wave = (sin(phase * 2f + i * 0.55f) * 0.5f + 0.5f) * 26f +
                                    (sin(phase * 3f - i * 0.35f) * 0.5f + 0.5f) * 14f
                                val amp = 5f + wave * vizIntensity
                                val x1 = cx + cos(angle) * baseRadius
                                val y1 = cy + sin(angle) * baseRadius
                                val x2 = cx + cos(angle) * (baseRadius + amp)
                                val y2 = cy + sin(angle) * (baseRadius + amp)
                                drawLine(
                                    color = if (i % 3 == 0) palette.accent else palette.accent.copy(alpha = 0.45f),
                                    start = Offset(x1, y1),
                                    end = Offset(x2, y2),
                                    strokeWidth = 5f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.76f)
                            .clip(CircleShape)
                            .background(palette.surface30)
                            .border(2.dp, palette.accent.copy(alpha = 0.55f), CircleShape)
                            .clickable { artPicker.launch(arrayOf("image/*")) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!customArtUri.isNullOrBlank()) {
                            AsyncImage(model = customArtUri, contentDescription = "Cover Art", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Icon(Play8Icons.Headphones, contentDescription = null, tint = palette.accent, modifier = Modifier.size(84.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            if (nextTrack != null) {
                Text(
                    "Up Next: ${nextTrack.title}",
                    color = Play8TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 8.dp, start = 12.dp, end = 12.dp)
                )
            }

            // Compact Badge Row: Speed/Pitch Memory, Crossfade, Preset
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterPill("${String.format("%.2f", playbackSpeed)}×", selected = playbackSpeed != 1.0f) { speedDialog = true }
                FilterPill(activePreset.label, selected = activePreset.name != "FLAT") { onOpenEqualizer() }
                if (crossfadeMs > 0) FilterPill("Fade ${crossfadeMs / 1000}s", selected = true) { viewModel.setCrossfadeMs(0) }
            }

            Spacer(Modifier.height(14.dp))

            // Action Row: Fav, Lyrics, Visualizer, Sleep, Queue
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                GlassCircleButton(
                    if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    "Favorite", active = isFav, size = 42.dp
                ) { current?.let { viewModel.toggleFavorite(it, isFav) } }
                GlassCircleButton(Play8Icons.Lyrics, "Lyrics", active = showLyrics, size = 42.dp) { showLyrics = !showLyrics }
                GlassCircleButton(Play8Icons.Wave, "Visualizer", active = visualizerEnabled, size = 42.dp) { viewModel.setVisualizerEnabled(!visualizerEnabled) }
                GlassCircleButton(Play8Icons.Timer, "Timer", active = sleepMin > 0, size = 42.dp) { sleepDialog = true }
                GlassCircleButton(Play8Icons.Queue, "Queue", active = showQueueSheet, size = 42.dp) { showQueueSheet = true }
            }

            Spacer(Modifier.height(12.dp))

            Slider(
                value = (displayPos.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f),
                onValueChange = { scrubbing = true; scrubPos = (it * safeDur).toLong() },
                onValueChangeFinished = { viewModel.seekTo(scrubPos); scrubbing = false },
                colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent, inactiveTrackColor = palette.borderSubtle)
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatDuration(displayPos), color = Play8TextSecondary, fontSize = 12.sp)
                Text(formatDuration(safeDur), color = Play8TextSecondary, fontSize = 12.sp)
            }

            Spacer(Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                GlassCircleButton(modeIcon, "Play Mode", active = playMode != PlayMode.SERIAL, size = 44.dp) { viewModel.cyclePlayMode() }
                GlassCircleButton(Play8Icons.SkipPrev, "Prev", size = 50.dp) { viewModel.playPrevious() }
                Box(
                    modifier = Modifier.size(66.dp).clip(CircleShape).background(palette.accent).clickable { viewModel.togglePlayPause() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(if (isPlaying) Play8Icons.Pause else Icons.Default.PlayArrow, contentDescription = null, tint = palette.onAccent, modifier = Modifier.size(34.dp))
                }
                GlassCircleButton(Play8Icons.SkipNext, "Next", size = 50.dp) { viewModel.playNext() }
                GlassCircleButton(Play8Icons.FastForward, "+10s", size = 44.dp) { viewModel.skipBy(10_000L) }
            }
            Spacer(Modifier.height(10.dp))
        }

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
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(palette.surface30.copy(alpha = 0.98f))
                    .border(1.dp, palette.borderSubtle, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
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
                                Text(track.artistName.ifBlank { track.folderName }, color = Play8TextSecondary, fontSize = 11.sp, maxLines = 1)
                            }
                            Text(formatDuration(track.durationMs), color = Play8TextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    if (speedDialog) {
        AlertDialog(
            onDismissRequest = { speedDialog = false },
            containerColor = palette.surface30,
            title = { Text("Speed, Pitch & Crossfade", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Speed: ${String.format("%.2f", playbackSpeed)}× (remembered per track)", color = Play8TextPrimary, fontSize = 12.sp)
                    Slider(
                        value = playbackSpeed,
                        onValueChange = { viewModel.setPlaybackSpeed(it) },
                        valueRange = 0.5f..2.5f,
                        colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                    )
                    Text("Pitch: ${String.format("%.2f", playbackPitch)}×", color = Play8TextPrimary, fontSize = 12.sp)
                    Slider(
                        value = playbackPitch,
                        onValueChange = { viewModel.setPlaybackPitch(it) },
                        valueRange = 0.6f..1.8f,
                        colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                    )
                    Text("Crossfade: ${if (crossfadeMs == 0) "Off (Gapless)" else "${crossfadeMs / 1000}s"}", color = Play8TextPrimary, fontSize = 12.sp)
                    Slider(
                        value = (crossfadeMs / 1000).toFloat(),
                        onValueChange = { viewModel.setCrossfadeMs(it.toInt() * 1000) },
                        valueRange = 0f..8f,
                        steps = 7,
                        colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.setPlaybackSpeed(1f); viewModel.setPlaybackPitch(1f); speedDialog = false }) {
                    Text("Reset 1×", color = Play8TextSecondary)
                }
            },
            dismissButton = {
                TextButton(onClick = { speedDialog = false }) { Text("Done", color = palette.accent, fontWeight = FontWeight.Bold) }
            }
        )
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
