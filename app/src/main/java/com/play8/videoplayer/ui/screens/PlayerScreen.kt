package com.play8.videoplayer.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.media.AudioManager
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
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
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.play8.videoplayer.data.model.AspectRatioMode
import com.play8.videoplayer.data.model.SubtitleStyle
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.playback.Play8PlaybackService
import com.play8.videoplayer.ui.components.GlassCard
import com.play8.videoplayer.ui.components.GlassIconButton
import com.play8.videoplayer.ui.components.GlassPill
import com.play8.videoplayer.ui.theme.Play8Cyan
import com.play8.videoplayer.ui.theme.Play8Teal
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    video: VideoItem,
    viewModel: MainViewModel,
    isInPipMode: Boolean,
    onEnterPip: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val subtitleStyle by viewModel.subtitleStyle.collectAsState()

    val trackSelector = remember { DefaultTrackSelector(context) }
    val exoPlayer = remember {
        ExoPlayer.Builder(context)
            .setTrackSelector(trackSelector)
            .build()
    }

    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var isAudioOnly by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(video.durationMs) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var longPress2x by remember { mutableStateOf(false) }
    var aspectModeIndex by remember { mutableIntStateOf(0) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var externalSubtitleUri by remember { mutableStateOf(video.subtitleUriString) }

    // HUD overlays
    var hudLabel by remember { mutableStateOf<String?>(null) }
    var hudIcon by remember { mutableStateOf(Icons.Default.VolumeUp) }
    var brightnessFraction by remember {
        mutableFloatStateOf(
            activity?.window?.attributes?.screenBrightness?.takeIf { it >= 0f } ?: 0.5f
        )
    }

    // Track sheets
    var speedDialogOpen by remember { mutableStateOf(false) }
    var audioDialogOpen by remember { mutableStateOf(false) }
    var subtitleDialogOpen by remember { mutableStateOf(false) }
    var audioTracks by remember { mutableStateOf<List<Pair<String, Tracks.Group>>>(emptyList()) }

    val subtitlePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            externalSubtitleUri = uri.toString()
        }
    }

    val aspectMode = AspectRatioMode.entries[aspectModeIndex]

    // Build and load MediaItem whenever video or subtitle changes
    LaunchedEffect(video.uriString, externalSubtitleUri) {
        val savedPos = viewModel.getSavedPosition(video.uriString)
        val itemBuilder = MediaItem.Builder().setUri(video.uriString)

        externalSubtitleUri?.let { subStr ->
            val mime = when {
                subStr.endsWith(".vtt", true) -> MimeTypes.TEXT_VTT
                subStr.endsWith(".ass", true) || subStr.endsWith(".ssa", true) -> MimeTypes.TEXT_SSA
                else -> MimeTypes.APPLICATION_SUBRIP
            }
            val subConfig = MediaItem.SubtitleConfiguration.Builder(Uri.parse(subStr))
                .setMimeType(mime)
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()
            itemBuilder.setSubtitleConfigurations(listOf(subConfig))
        }

        val currentPos = exoPlayer.currentPosition.takeIf { it > 0L } ?: savedPos
        exoPlayer.setMediaItem(itemBuilder.build())
        exoPlayer.prepare()
        if (currentPos > 2000L && !video.isNetworkStream) {
            exoPlayer.seekTo(currentPos)
        }
        exoPlayer.playWhenReady = true
    }

    // Immersive fullscreen & listener lifecycle
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onTracksChanged(tracks: Tracks) {
                val found = mutableListOf<Pair<String, Tracks.Group>>()
                tracks.groups.forEachIndexed { idx, group ->
                    if (group.type == C.TRACK_TYPE_AUDIO) {
                        val format = group.getTrackFormat(0)
                        val label = format.label ?: format.language?.uppercase() ?: "Audio Track ${idx + 1}"
                        found.add(label to group)
                    }
                }
                audioTracks = found
            }
        }
        exoPlayer.addListener(listener)

        activity?.window?.let { window ->
            WindowCompat.setDecorFitsSystemWindows(window, false)
            WindowInsetsControllerCompat(window, window.decorView).apply {
                hide(WindowInsetsCompat.Type.systemBars())
                systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }

        onDispose {
            viewModel.savePlaybackProgress(
                uri = video.uriString,
                title = video.title,
                positionMs = exoPlayer.currentPosition,
                durationMs = exoPlayer.duration.coerceAtLeast(0L),
                isStream = video.isNetworkStream
            )
            exoPlayer.removeListener(listener)
            exoPlayer.release()
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.window?.let { window ->
                WindowInsetsControllerCompat(window, window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Poll position and periodically persist resume state
    LaunchedEffect(exoPlayer) {
        var tick = 0
        while (true) {
            currentPosition = exoPlayer.currentPosition.coerceAtLeast(0L)
            duration = exoPlayer.duration.coerceAtLeast(video.durationMs)
            tick++
            if (tick % 10 == 0 && isPlaying) {
                viewModel.savePlaybackProgress(
                    uri = video.uriString,
                    title = video.title,
                    positionMs = currentPosition,
                    durationMs = duration,
                    isStream = video.isNetworkStream
                )
            }
            delay(500L)
        }
    }

    // Auto-hide HUD badge
    LaunchedEffect(hudLabel) {
        if (hudLabel != null) {
            delay(1100L)
            hudLabel = null
        }
    }

    // Auto-hide controls
    LaunchedEffect(controlsVisible, isPlaying) {
        if (controlsVisible && isPlaying && !speedDialogOpen && !audioDialogOpen && !subtitleDialogOpen) {
            delay(4000L)
            controlsVisible = false
        }
    }

    BackHandler {
        if (isLocked) {
            controlsVisible = true
        } else {
            onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Video surface with pinch-to-zoom & aspect ratio control
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { view ->
                view.resizeMode = when (aspectMode) {
                    AspectRatioMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    AspectRatioMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    AspectRatioMode.STRETCH -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    AspectRatioMode.RATIO_16_9 -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                }
                view.subtitleView?.apply {
                    setFixedTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, subtitleStyle.fontSizeSp)
                    val bgColor = AndroidColor.argb(
                        (subtitleStyle.bgAlpha * 255).toInt().coerceIn(0, 255),
                        0, 0, 0
                    )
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
                .graphicsLayer(
                    scaleX = zoomScale,
                    scaleY = zoomScale
                )
        )

        if (isAudioOnly) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xEE060C14)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Headphones, contentDescription = null, tint = Play8Cyan, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Audio-Only Mode", color = Play8TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(video.title, color = Play8TextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Gesture layer (Tap, Double-Tap ±10s, Long-press 2×, Vertical Brightness/Volume, Horizontal Seek, Pinch-Zoom)
        if (!isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isLocked) {
                        detectTapGestures(
                            onTap = { controlsVisible = !controlsVisible },
                            onDoubleTap = { offset ->
                                if (isLocked) return@detectTapGestures
                                val isLeft = offset.x < size.width / 2f
                                val delta = if (isLeft) -10_000L else 10_000L
                                val target = (exoPlayer.currentPosition + delta).coerceIn(0L, duration.coerceAtLeast(0L))
                                exoPlayer.seekTo(target)
                                hudIcon = if (isLeft) Icons.Default.FastRewind else Icons.Default.FastForward
                                hudLabel = if (isLeft) "-10s" else "+10s"
                            },
                            onLongPress = {
                                if (isLocked) return@detectTapGestures
                                longPress2x = true
                                exoPlayer.setPlaybackSpeed(2f)
                                hudIcon = Icons.Default.Speed
                                hudLabel = "2.0× Speed"
                            },
                            onPress = {
                                tryAwaitRelease()
                                if (longPress2x) {
                                    longPress2x = false
                                    exoPlayer.setPlaybackSpeed(playbackSpeed)
                                    hudLabel = null
                                }
                            }
                        )
                    }
                    .pointerInput(isLocked) {
                        if (isLocked) return@pointerInput
                        detectTransformGestures { _, _, zoom, _ ->
                            if (zoom != 1f) {
                                zoomScale = (zoomScale * zoom).coerceIn(1f, 3.0f)
                                hudIcon = Icons.Default.AspectRatio
                                hudLabel = String.format("Zoom %.1f×", zoomScale)
                            }
                        }
                    }
                    .pointerInput(isLocked) {
                        if (isLocked) return@pointerInput
                        var startX = 0f
                        detectVerticalDragGestures(
                            onDragStart = { startX = it.x },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                val deltaFraction = -dragAmount / size.height.toFloat()
                                if (startX < size.width / 2f) {
                                    brightnessFraction = (brightnessFraction + deltaFraction * 1.4f).coerceIn(0.02f, 1f)
                                    activity?.window?.attributes = activity?.window?.attributes?.apply {
                                        screenBrightness = brightnessFraction
                                    }
                                    hudIcon = Icons.Default.BrightnessHigh
                                    hudLabel = "Brightness ${(brightnessFraction * 100).toInt()}%"
                                } else {
                                    val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                    val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                    val deltaVol = (deltaFraction * maxVol * 1.8f).toInt()
                                    if (deltaVol != 0) {
                                        val nextVol = (curVol + deltaVol).coerceIn(0, maxVol)
                                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, nextVol, 0)
                                        hudIcon = Icons.Default.VolumeUp
                                        hudLabel = "Volume ${(nextVol * 100 / maxVol)}%"
                                    }
                                }
                            }
                        )
                    }
                    .pointerInput(isLocked) {
                        if (isLocked) return@pointerInput
                        var seekAccumulator = 0L
                        detectHorizontalDragGestures(
                            onDragStart = { seekAccumulator = exoPlayer.currentPosition },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                seekAccumulator = (seekAccumulator + (dragAmount * 120).toLong())
                                    .coerceIn(0L, duration.coerceAtLeast(0L))
                                hudIcon = if (dragAmount >= 0) Icons.Default.FastForward else Icons.Default.FastRewind
                                hudLabel = "${formatDuration(seekAccumulator)} / ${formatDuration(duration)}"
                            },
                            onDragEnd = {
                                exoPlayer.seekTo(seekAccumulator)
                            }
                        )
                    }
            )
        }

        // Translucent HUD indicator (Volume / Brightness / Seek / Zoom / 2×)
        AnimatedVisibility(
            visible = hudLabel != null && !isInPipMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            GlassCard(cornerRadius = 18.dp) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(hudIcon, contentDescription = null, tint = Play8Cyan)
                    Spacer(Modifier.width(10.dp))
                    Text(hudLabel.orEmpty(), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Lock button when controls are locked
        if (isLocked && controlsVisible && !isInPipMode) {
            GlassIconButton(
                icon = Icons.Default.Lock,
                contentDescription = "Unlock controls",
                active = true,
                onClick = { isLocked = false },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 24.dp)
            )
        }

        // Full glassmorphic overlay controls
        AnimatedVisibility(
            visible = controlsVisible && !isLocked && !isInPipMode,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(listOf(Color(0xBB000000), Color.Transparent))
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassIconButton(icon = Icons.Default.ArrowBack, contentDescription = "Back", onClick = onBack, size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = video.title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    GlassIconButton(
                        icon = Icons.Default.Audiotrack,
                        contentDescription = "Audio tracks",
                        onClick = { audioDialogOpen = true },
                        size = 36.dp
                    )
                    Spacer(Modifier.width(6.dp))
                    GlassIconButton(
                        icon = Icons.Default.Subtitles,
                        contentDescription = "Subtitles",
                        onClick = { subtitleDialogOpen = true },
                        size = 36.dp
                    )
                    Spacer(Modifier.width(6.dp))
                    GlassIconButton(
                        icon = Icons.Default.Headphones,
                        contentDescription = "Audio only",
                        active = isAudioOnly,
                        onClick = {
                            isAudioOnly = !isAudioOnly
                            if (isAudioOnly) {
                                context.startService(Intent(context, Play8PlaybackService::class.java))
                            }
                        },
                        size = 36.dp
                    )
                }

                // Center Play/Pause
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassIconButton(
                        icon = Icons.Default.FastRewind,
                        contentDescription = "Back 10s",
                        onClick = { exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)) },
                        size = 48.dp
                    )
                    GlassIconButton(
                        icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        active = true,
                        onClick = { if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play() },
                        size = 64.dp
                    )
                    GlassIconButton(
                        icon = Icons.Default.FastForward,
                        contentDescription = "Forward 10s",
                        onClick = { exoPlayer.seekTo((exoPlayer.currentPosition + 10_000L).coerceAtMost(duration.coerceAtLeast(0L))) },
                        size = 48.dp
                    )
                }

                // Bottom Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000)))
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(formatDuration(currentPosition), color = Color.White, fontSize = 12.sp)
                        Slider(
                            value = if (duration > 0L) (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f,
                            onValueChange = { frac ->
                                currentPosition = (frac * duration).toLong()
                            },
                            onValueChangeFinished = {
                                exoPlayer.seekTo(currentPosition)
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Play8Cyan,
                                activeTrackColor = Play8Cyan,
                                inactiveTrackColor = Color(0x44FFFFFF)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.dp)
                        )
                        Text(formatDuration(duration), color = Play8TextSecondary, fontSize = 12.sp)
                    }

                    Spacer(Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassIconButton(
                            icon = Icons.Default.LockOpen,
                            contentDescription = "Lock screen",
                            onClick = { isLocked = true },
                            size = 38.dp
                        )
                        GlassPill(
                            text = "${String.format("%.2g", playbackSpeed)}×",
                            selected = playbackSpeed != 1f,
                            onClick = { speedDialogOpen = true }
                        )
                        GlassPill(
                            text = aspectMode.label,
                            onClick = {
                                aspectModeIndex = (aspectModeIndex + 1) % AspectRatioMode.entries.size
                                zoomScale = 1f
                            }
                        )
                        GlassIconButton(
                            icon = Icons.Default.PictureInPictureAlt,
                            contentDescription = "PiP",
                            onClick = onEnterPip,
                            size = 38.dp
                        )
                        GlassIconButton(
                            icon = Icons.Default.ScreenRotation,
                            contentDescription = "Rotate",
                            onClick = {
                                activity?.requestedOrientation =
                                    if (activity?.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
                                        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                    } else {
                                        ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                    }
                            },
                            size = 38.dp
                        )
                    }
                }
            }
        }
    }

    // Playback Speed Dialog
    if (speedDialogOpen) {
        val speeds = listOf(0.25f, 0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f, 3f, 4f)
        AlertDialog(
            onDismissRequest = { speedDialogOpen = false },
            containerColor = Color(0xFF0E1D2B),
            title = { Text("Playback Speed", color = Play8TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    speeds.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { spd ->
                                GlassPill(
                                    text = "${spd}×",
                                    selected = playbackSpeed == spd,
                                    onClick = {
                                        playbackSpeed = spd
                                        exoPlayer.setPlaybackSpeed(spd)
                                        speedDialogOpen = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { speedDialogOpen = false }) { Text("Close", color = Play8Cyan) }
            }
        )
    }

    // Audio Track Selector Dialog
    if (audioDialogOpen) {
        AlertDialog(
            onDismissRequest = { audioDialogOpen = false },
            containerColor = Color(0xFF0E1D2B),
            title = { Text("Audio Track", color = Play8TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (audioTracks.isEmpty()) {
                        Text("Only one audio track detected.", color = Play8TextSecondary)
                    } else {
                        audioTracks.forEach { (label, group) ->
                            GlassPill(
                                text = label,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                        .buildUpon()
                                        .setOverrideForType(
                                            androidx.media3.common.TrackSelectionOverride(group.mediaTrackGroup, 0)
                                        )
                                        .build()
                                    audioDialogOpen = false
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { audioDialogOpen = false }) { Text("Close", color = Play8Cyan) }
            }
        )
    }

    // Subtitle Options & Style Dialog
    if (subtitleDialogOpen) {
        AlertDialog(
            onDismissRequest = { subtitleDialogOpen = false },
            containerColor = Color(0xFF0E1D2B),
            title = { Text("Subtitles & Style", color = Play8TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassPill(
                        text = "Pick .srt / .ass / .vtt file",
                        selected = true,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { subtitlePicker.launch(arrayOf("*/*")) }
                    )
                    Text("Size: ${subtitleStyle.fontSizeSp.toInt()}sp", color = Play8TextSecondary, fontSize = 12.sp)
                    Slider(
                        value = subtitleStyle.fontSizeSp,
                        onValueChange = { viewModel.updateSubtitleStyle(subtitleStyle.copy(fontSizeSp = it)) },
                        valueRange = 12f..32f,
                        colors = SliderDefaults.colors(thumbColor = Play8Cyan, activeTrackColor = Play8Cyan)
                    )
                    Text("Bottom Offset: ${subtitleStyle.bottomPaddingDp.toInt()}dp", color = Play8TextSecondary, fontSize = 12.sp)
                    Slider(
                        value = subtitleStyle.bottomPaddingDp,
                        onValueChange = { viewModel.updateSubtitleStyle(subtitleStyle.copy(bottomPaddingDp = it)) },
                        valueRange = 16f..140f,
                        colors = SliderDefaults.colors(thumbColor = Play8Cyan, activeTrackColor = Play8Cyan)
                    )
                    Text("Background Opacity: ${(subtitleStyle.bgAlpha * 100).toInt()}%", color = Play8TextSecondary, fontSize = 12.sp)
                    Slider(
                        value = subtitleStyle.bgAlpha,
                        onValueChange = { viewModel.updateSubtitleStyle(subtitleStyle.copy(bgAlpha = it)) },
                        valueRange = 0f..0.9f,
                        colors = SliderDefaults.colors(thumbColor = Play8Cyan, activeTrackColor = Play8Cyan)
                    )
                    Text("Color", color = Play8TextSecondary, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0xFFFFFFFFL to "White", 0xFFFFFF00L to "Yellow", 0xFF00E5FFL to "Cyan").forEach { (argb, name) ->
                            GlassPill(
                                text = name,
                                selected = subtitleStyle.textColorArgb == argb,
                                onClick = { viewModel.updateSubtitleStyle(subtitleStyle.copy(textColorArgb = argb)) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sync Delay: ${subtitleStyle.syncDelayMs}ms", color = Play8TextSecondary, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlassPill(text = "-250ms") {
                                viewModel.updateSubtitleStyle(
                                    subtitleStyle.copy(syncDelayMs = subtitleStyle.syncDelayMs - 250L)
                                )
                            }
                            GlassPill(text = "+250ms") {
                                viewModel.updateSubtitleStyle(
                                    subtitleStyle.copy(syncDelayMs = subtitleStyle.syncDelayMs + 250L)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { subtitleDialogOpen = false }) { Text("Done", color = Play8Cyan) }
            }
        )
    }
}
