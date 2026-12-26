package com.play8.videoplayer.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.media.AudioManager
import android.net.Uri
import android.view.LayoutInflater
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.play8.videoplayer.R
import com.play8.videoplayer.data.model.AspectRatioMode
import com.play8.videoplayer.data.model.LoopMode
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.ui.components.DarkCard
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.Play8Green
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    viewModel: MainViewModel,
    isInPipMode: Boolean,
    onEnterPip: () -> Unit,
    onSwitchToAudio: () -> Unit,
    onOpenSubtitleSettings: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    val controller by viewModel.controllerFlow.collectAsState()
    val video by viewModel.currentVideo.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val positionMs by viewModel.positionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    val shuffleEnabled by viewModel.shuffleEnabled.collectAsState()
    val loopMode by viewModel.loopMode.collectAsState()
    val subtitleStyle by viewModel.subtitleStyle.collectAsState()

    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var longPress2x by remember { mutableStateOf(false) }
    var aspectIndex by remember { mutableIntStateOf(0) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var hudLabel by remember { mutableStateOf<String?>(null) }
    var hudIcon by remember { mutableStateOf(Play8Icons.Volume) }
    var brightnessFraction by remember {
        mutableFloatStateOf(activity?.window?.attributes?.screenBrightness?.takeIf { it >= 0f } ?: 0.5f)
    }

    var speedDialog by remember { mutableStateOf(false) }
    var audioDialog by remember { mutableStateOf(false) }
    var audioTracks by remember { mutableStateOf<List<Pair<String, Tracks.Group>>>(emptyList()) }

    val subtitlePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            viewModel.attachExternalSubtitle(uri.toString())
        }
    }

    val aspectMode = AspectRatioMode.entries[aspectIndex]

    DisposableEffect(controller) {
        val listener = object : Player.Listener {
            override fun onTracksChanged(tracks: Tracks) {
                val found = mutableListOf<Pair<String, Tracks.Group>>()
                tracks.groups.forEachIndexed { idx, g ->
                    if (g.type == C.TRACK_TYPE_AUDIO) {
                        val fmt = g.getTrackFormat(0)
                        found.add((fmt.label ?: fmt.language?.uppercase() ?: "Track ${idx + 1}") to g)
                    }
                }
                audioTracks = found
            }
        }
        controller?.addListener(listener)

        activity?.window?.let { window ->
            WindowCompat.setDecorFitsSystemWindows(window, false)
            WindowInsetsControllerCompat(window, window.decorView).apply {
                hide(WindowInsetsCompat.Type.systemBars())
                systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }

        onDispose {
            controller?.removeListener(listener)
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.window?.let { window ->
                WindowInsetsControllerCompat(window, window.decorView).show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    LaunchedEffect(hudLabel) {
        if (hudLabel != null) {
            delay(1000L)
            hudLabel = null
        }
    }

    LaunchedEffect(controlsVisible, isPlaying) {
        if (controlsVisible && isPlaying && !speedDialog && !audioDialog) {
            delay(4000L)
            controlsVisible = false
        }
    }

    BackHandler {
        if (isLocked) controlsVisible = true else {
            viewModel.stopIfNotBackgroundAllowed()
            onBack()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Inflate PlayerView with TextureView (fixes BLACK video screen on Android 11!)
        AndroidView(
            factory = { ctx ->
                (LayoutInflater.from(ctx).inflate(R.layout.play8_player_view, null) as PlayerView).apply {
                    player = controller
                }
            },
            update = { view ->
                if (view.player !== controller) view.player = controller
                view.resizeMode = when (aspectMode) {
                    AspectRatioMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    AspectRatioMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    AspectRatioMode.STRETCH -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    AspectRatioMode.RATIO_16_9 -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                }
                view.subtitleView?.apply {
                    setFixedTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, subtitleStyle.fontSizeSp)
                    val bgColor = AndroidColor.argb((subtitleStyle.bgAlpha * 255).toInt().coerceIn(0, 255), 0, 0, 0)
                    setStyle(
                        CaptionStyleCompat(
                            subtitleStyle.composeColor.toArgb(),
                            bgColor,
                            AndroidColor.TRANSPARENT,
                            CaptionStyleCompat.EDGE_TYPE_OUTLINE,
                            AndroidColor.BLACK,
                            null
                        )
                    )
                    setPadding(24, 0, 24, subtitleStyle.bottomPaddingDp.toInt().coerceAtLeast(16))
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(scaleX = zoomScale, scaleY = zoomScale)
        )

        // Gesture layer
        if (!isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isLocked) {
                        detectTapGestures(
                            onTap = { controlsVisible = !controlsVisible },
                            onDoubleTap = { offset ->
                                if (isLocked) return@detectTapGestures
                                val left = offset.x < size.width / 2f
                                viewModel.skipBy(if (left) -10_000L else 10_000L)
                                hudIcon = if (left) Play8Icons.FastRewind else Play8Icons.FastForward
                                hudLabel = if (left) "-10s" else "+10s"
                            },
                            onLongPress = {
                                if (isLocked) return@detectTapGestures
                                longPress2x = true
                                controller?.setPlaybackSpeed(2f)
                                hudIcon = Play8Icons.FastForward
                                hudLabel = "2.0× Speed"
                            },
                            onPress = {
                                tryAwaitRelease()
                                if (longPress2x) {
                                    longPress2x = false
                                    controller?.setPlaybackSpeed(playbackSpeed)
                                    hudLabel = null
                                }
                            }
                        )
                    }
                    .pointerInput(isLocked) {
                        if (isLocked) return@pointerInput
                        detectTransformGestures { _, _, zoom, _ ->
                            if (zoom != 1f) {
                                zoomScale = (zoomScale * zoom).coerceIn(1f, 3f)
                                hudIcon = Play8Icons.Grid
                                hudLabel = String.format("Zoom %.1f×", zoomScale)
                            }
                        }
                    }
                    .pointerInput(isLocked) {
                        if (isLocked) return@pointerInput
                        var startX = 0f
                        detectVerticalDragGestures(
                            onDragStart = { startX = it.x },
                            onVerticalDrag = { change, drag ->
                                change.consume()
                                val delta = -drag / size.height.toFloat()
                                if (startX < size.width / 2f) {
                                    brightnessFraction = (brightnessFraction + delta * 1.4f).coerceIn(0.02f, 1f)
                                    activity?.window?.attributes = activity?.window?.attributes?.apply {
                                        screenBrightness = brightnessFraction
                                    }
                                    hudIcon = Play8Icons.Brightness
                                    hudLabel = "Brightness ${(brightnessFraction * 100).toInt()}%"
                                } else {
                                    val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                    val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                    val dv = (delta * maxVol * 1.8f).toInt()
                                    if (dv != 0) {
                                        val next = (curVol + dv).coerceIn(0, maxVol)
                                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
                                        hudIcon = Play8Icons.Volume
                                        hudLabel = "Volume ${(next * 100 / maxVol)}%"
                                    }
                                }
                            }
                        )
                    }
                    .pointerInput(isLocked) {
                        if (isLocked) return@pointerInput
                        var targetSeek = 0L
                        detectHorizontalDragGestures(
                            onDragStart = { targetSeek = positionMs },
                            onHorizontalDrag = { change, drag ->
                                change.consume()
                                targetSeek = (targetSeek + (drag * 120).toLong()).coerceIn(0L, durationMs.coerceAtLeast(0L))
                                hudIcon = if (drag >= 0) Play8Icons.FastForward else Play8Icons.FastRewind
                                hudLabel = "${formatDuration(targetSeek)} / ${formatDuration(durationMs)}"
                            },
                            onDragEnd = { viewModel.seekTo(targetSeek) }
                        )
                    }
            )
        }

        // HUD Feedback
        AnimatedVisibility(
            visible = hudLabel != null && !isInPipMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            DarkCard(cornerRadius = 16.dp) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(hudIcon, contentDescription = null, tint = Play8Green)
                    Spacer(Modifier.width(10.dp))
                    Text(hudLabel.orEmpty(), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Lock button when screen locked
        if (isLocked && controlsVisible && !isInPipMode) {
            GlassCircleButton(
                icon = Icons.Default.Lock,
                contentDescription = "Unlock",
                active = true,
                onClick = { isLocked = false },
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 22.dp)
            )
        }

        // Overlay controls
        AnimatedVisibility(
            visible = controlsVisible && !isLocked && !isInPipMode,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(Brush.verticalGradient(listOf(Color(0xD0000000), Color.Transparent)))
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCircleButton(icon = Icons.Default.ArrowBack, contentDescription = "Back", onClick = {
                        viewModel.stopIfNotBackgroundAllowed()
                        onBack()
                    }, size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = video?.title ?: "Play8",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    GlassCircleButton(icon = Play8Icons.AudioTrack, contentDescription = "Audio", onClick = { audioDialog = true }, size = 36.dp)
                    Spacer(Modifier.width(6.dp))
                    GlassCircleButton(icon = Play8Icons.Subtitles, contentDescription = "Subtitles", onClick = { subtitlePicker.launch(arrayOf("*/*")) }, size = 36.dp)
                    Spacer(Modifier.width(6.dp))
                    GlassCircleButton(icon = Play8Icons.Headphones, contentDescription = "Audio Screen", onClick = onSwitchToAudio, size = 36.dp)
                }

                // Center playback controls (Prev / Rewind / Play / Forward / Next)
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCircleButton(icon = Play8Icons.SkipPrev, contentDescription = "Previous", onClick = { viewModel.playPrevious() }, size = 44.dp)
                    GlassCircleButton(icon = Play8Icons.FastRewind, contentDescription = "-10s", onClick = { viewModel.skipBy(-10_000L) }, size = 44.dp)
                    GlassCircleButton(
                        icon = if (isPlaying) Play8Icons.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        active = true,
                        onClick = { viewModel.togglePlayPause() },
                        size = 66.dp,
                        iconSize = 32.dp
                    )
                    GlassCircleButton(icon = Play8Icons.FastForward, contentDescription = "+10s", onClick = { viewModel.skipBy(10_000L) }, size = 44.dp)
                    GlassCircleButton(icon = Play8Icons.SkipNext, contentDescription = "Next", onClick = { viewModel.playNext() }, size = 44.dp)
                }

                // Bottom bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDC000000))))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(formatDuration(positionMs), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Slider(
                            value = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f,
                            onValueChange = { viewModel.seekTo((it * durationMs).toLong()) },
                            colors = SliderDefaults.colors(
                                thumbColor = Play8Green,
                                activeTrackColor = Play8Green,
                                inactiveTrackColor = Color(0x44FFFFFF)
                            ),
                            modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
                        )
                        Text(formatDuration(durationMs), color = Play8TextSecondary, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassCircleButton(icon = Icons.Default.Lock, contentDescription = "Lock", onClick = { isLocked = true }, size = 36.dp)
                        GlassCircleButton(icon = Play8Icons.Shuffle, contentDescription = "Shuffle", active = shuffleEnabled, onClick = { viewModel.toggleShuffle() }, size = 36.dp)
                        FilterPill(
                            text = loopMode.label,
                            selected = loopMode != LoopMode.OFF,
                            onClick = { viewModel.cycleLoopMode() }
                        )
                        FilterPill(
                            text = "${String.format("%.2g", playbackSpeed)}×",
                            selected = playbackSpeed != 1f,
                            onClick = { speedDialog = true }
                        )
                        FilterPill(
                            text = aspectMode.label,
                            selected = false,
                            onClick = { aspectIndex = (aspectIndex + 1) % AspectRatioMode.entries.size; zoomScale = 1f }
                        )
                        GlassCircleButton(icon = Play8Icons.PiP, contentDescription = "PiP", onClick = onEnterPip, size = 36.dp)
                        GlassCircleButton(
                            icon = Play8Icons.Rotate,
                            contentDescription = "Rotate",
                            onClick = {
                                activity?.requestedOrientation =
                                    if (activity?.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
                                        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                    else ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                            },
                            size = 36.dp
                        )
                    }
                }
            }
        }
    }

    if (speedDialog) {
        val speeds = listOf(0.25f, 0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f, 3f, 4f)
        AlertDialog(
            onDismissRequest = { speedDialog = false },
            containerColor = Color(0xFF141816),
            title = { Text("Playback Speed", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    speeds.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { spd ->
                                FilterPill(text = "${spd}×", selected = playbackSpeed == spd) {
                                    viewModel.setPlaybackSpeed(spd)
                                    speedDialog = false
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { speedDialog = false; onOpenSubtitleSettings() }) {
                    Text("Subtitle Settings", color = Play8Green)
                }
            }
        )
    }

    if (audioDialog) {
        AlertDialog(
            onDismissRequest = { audioDialog = false },
            containerColor = Color(0xFF141816),
            title = { Text("Audio Track", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (audioTracks.isEmpty()) {
                        Text("Single audio track detected.", color = Play8TextSecondary)
                    } else {
                        audioTracks.forEach { (label, g) ->
                            FilterPill(text = label, selected = false, modifier = Modifier.fillMaxWidth()) {
                                controller?.trackSelectionParameters = controller!!.trackSelectionParameters
                                    .buildUpon()
                                    .setOverrideForType(androidx.media3.common.TrackSelectionOverride(g.mediaTrackGroup, 0))
                                    .build()
                                audioDialog = false
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { audioDialog = false }) { Text("Close", color = Play8Green) } }
        )
    }
}
