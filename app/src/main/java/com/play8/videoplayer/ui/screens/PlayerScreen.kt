package com.play8.videoplayer.ui.screens

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.media.AudioManager
import android.net.Uri
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import com.play8.videoplayer.data.model.PlayMode
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.ui.components.AdaptiveGlassSurface
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    viewModel: Play8ViewModel,
    isInPipMode: Boolean,
    onEnterPip: () -> Unit,
    onSwitchToAudio: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    val controller by viewModel.controllerFlow.collectAsState()
    val video by viewModel.currentVideo.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val positionMs by viewModel.positionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    val playMode by viewModel.playMode.collectAsState()
    val subtitleStyle by viewModel.subtitleStyle.collectAsState()
    val seekSens by viewModel.seekSens.collectAsState()
    val volSens by viewModel.volSens.collectAsState()
    val brightSens by viewModel.brightSens.collectAsState()
    val pendingResume by viewModel.pendingResumeMs.collectAsState()
    val abStart by viewModel.abStartMs.collectAsState()
    val abEnd by viewModel.abEndMs.collectAsState()
    val sleepMin by viewModel.sleepRemainingMin.collectAsState()

    var playerViewRef by remember { mutableStateOf<PlayerView?>(null) }
    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var longPress2x by remember { mutableStateOf(false) }
    var speedBarOpen by remember { mutableStateOf(false) }
    var sleepDialog by remember { mutableStateOf(false) }
    var aspectIndex by remember { mutableIntStateOf(0) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var hudLabel by remember { mutableStateOf<String?>(null) }
    var hudIcon by remember { mutableStateOf(Play8Icons.Volume) }
    var brightnessFraction by remember {
        mutableFloatStateOf(activity?.window?.attributes?.screenBrightness?.takeIf { it >= 0f } ?: 0.5f)
    }

    val subtitlePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            viewModel.attachExternalSubtitle(uri.toString())
        }
    }

    val aspectMode = AspectRatioMode.entries[aspectIndex]

    DisposableEffect(Unit) {
        activity?.window?.let { w ->
            WindowCompat.setDecorFitsSystemWindows(w, false)
            WindowInsetsControllerCompat(w, w.decorView).apply {
                hide(WindowInsetsCompat.Type.systemBars())
                systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.window?.let { w -> WindowInsetsControllerCompat(w, w.decorView).show(WindowInsetsCompat.Type.systemBars()) }
        }
    }

    LaunchedEffect(hudLabel) {
        if (hudLabel != null) { delay(950L); hudLabel = null }
    }

    LaunchedEffect(controlsVisible, isPlaying, speedBarOpen) {
        if (controlsVisible && isPlaying && !speedBarOpen && !sleepDialog && pendingResume == null) {
            delay(4000L)
            controlsVisible = false
        }
    }

    BackHandler {
        if (isLocked) controlsVisible = true
        else if (speedBarOpen) speedBarOpen = false
        else { viewModel.pauseIfNotBgAllowed(); onBack() }
    }

    val modeIcon = when (playMode) {
        PlayMode.SERIAL -> Play8Icons.Serial
        PlayMode.SHUFFLE -> Play8Icons.Shuffle
        PlayMode.LOOP_ONE -> Play8Icons.Repeat
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                (LayoutInflater.from(ctx).inflate(R.layout.play8_player_view, null) as PlayerView).apply {
                    player = controller
                    playerViewRef = this
                }
            },
            update = { view ->
                playerViewRef = view
                if (view.player !== controller) view.player = controller
                view.resizeMode = when (aspectMode) {
                    AspectRatioMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    AspectRatioMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    AspectRatioMode.STRETCH -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    AspectRatioMode.RATIO_16_9 -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                }
                view.subtitleView?.apply {
                    setFixedTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, subtitleStyle.fontSizeSp)
                    val bg = AndroidColor.argb((subtitleStyle.bgAlpha * 255).toInt().coerceIn(0, 255), 0, 0, 0)
                    setStyle(CaptionStyleCompat(subtitleStyle.composeColor.toArgb(), bg, AndroidColor.TRANSPARENT, CaptionStyleCompat.EDGE_TYPE_OUTLINE, AndroidColor.BLACK, null))
                    setPadding(24, 0, 24, subtitleStyle.bottomPaddingDp.toInt().coerceAtLeast(16))
                }
            },
            modifier = Modifier.fillMaxSize().graphicsLayer(scaleX = zoomScale, scaleY = zoomScale)
        )

        // Gesture layer (NON-OVERLAPPING: hides main controls when skipping!)
        if (!isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isLocked) {
                        detectTapGestures(
                            onTap = {
                                if (speedBarOpen) speedBarOpen = false
                                else controlsVisible = !controlsVisible
                            },
                            onDoubleTap = { offset ->
                                if (isLocked) return@detectTapGestures
                                val left = offset.x < size.width / 2f
                                viewModel.skipBy(if (left) -10_000L else 10_000L)
                                controlsVisible = false // Hide main overlay so skip overlay NEVER overlaps!
                                speedBarOpen = false
                                hudIcon = if (left) Play8Icons.FastRewind else Play8Icons.FastForward
                                hudLabel = if (left) "-10s" else "+10s"
                            },
                            onLongPress = {
                                if (isLocked) return@detectTapGestures
                                longPress2x = true
                                controlsVisible = false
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
                                controlsVisible = false
                                hudIcon = Play8Icons.Grid
                                hudLabel = String.format("Zoom %.1f×", zoomScale)
                            }
                        }
                    }
                    .pointerInput(isLocked, volSens, brightSens) {
                        if (isLocked) return@pointerInput
                        var startX = 0f
                        detectVerticalDragGestures(
                            onDragStart = { startX = it.x; controlsVisible = false },
                            onVerticalDrag = { change, drag ->
                                change.consume()
                                val delta = -drag / size.height.toFloat()
                                if (startX < size.width / 2f) {
                                    brightnessFraction = (brightnessFraction + delta * 1.4f * brightSens).coerceIn(0.02f, 1f)
                                    activity?.window?.attributes = activity?.window?.attributes?.apply { screenBrightness = brightnessFraction }
                                    hudIcon = Play8Icons.Brightness
                                    hudLabel = "Brightness ${(brightnessFraction * 100).toInt()}%"
                                } else {
                                    val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                    val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                    val dv = (delta * maxVol * 1.8f * volSens).toInt()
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
                    .pointerInput(isLocked, seekSens) {
                        if (isLocked) return@pointerInput
                        var targetSeek = 0L
                        detectHorizontalDragGestures(
                            onDragStart = { targetSeek = positionMs; controlsVisible = false },
                            onHorizontalDrag = { change, drag ->
                                change.consume()
                                targetSeek = (targetSeek + (drag * 120 * seekSens).toLong()).coerceIn(0L, durationMs.coerceAtLeast(0L))
                                hudIcon = if (drag >= 0) Play8Icons.FastForward else Play8Icons.FastRewind
                                hudLabel = "${formatDuration(targetSeek)} / ${formatDuration(durationMs)}"
                            },
                            onDragEnd = { viewModel.seekTo(targetSeek) }
                        )
                    }
            )
        }

        // Clean centered Skip / HUD badge (only visible when main overlay is hidden!)
        AnimatedVisibility(
            visible = hudLabel != null && !isInPipMode,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            AdaptiveGlassSurface(cornerRadius = 22.dp, accentBorder = true) {
                Row(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(hudIcon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(hudLabel.orEmpty(), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        if (isLocked && controlsVisible && !isInPipMode) {
            GlassCircleButton(
                icon = Icons.Default.Lock, contentDescription = "Unlock", active = true,
                onClick = { isLocked = false },
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp)
            )
        }

        // Main Redesigned Bold Controls Overlay
        AnimatedVisibility(
            visible = controlsVisible && !isLocked && !isInPipMode && hudLabel == null,
            enter = fadeIn(), exit = fadeOut()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(Brush.verticalGradient(listOf(Color(0xD8000000), Color.Transparent)))
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCircleButton(icon = Icons.Default.ArrowBack, contentDescription = "Back", size = 38.dp, onClick = { viewModel.pauseIfNotBgAllowed(); onBack() })
                    Spacer(Modifier.width(10.dp))
                    Text(
                        video?.title ?: "Play8",
                        color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    GlassCircleButton(icon = Play8Icons.Subtitles, contentDescription = "Subtitles", size = 36.dp, onClick = { subtitlePicker.launch(arrayOf("*/*")) })
                    Spacer(Modifier.width(6.dp))
                    GlassCircleButton(icon = Play8Icons.Camera, contentDescription = "Screenshot", size = 36.dp, onClick = {
                        saveTextureScreenshot(context, playerViewRef)
                    })
                    Spacer(Modifier.width(6.dp))
                    GlassCircleButton(icon = Play8Icons.Timer, contentDescription = "Sleep Timer", active = sleepMin > 0, size = 36.dp, onClick = { sleepDialog = true })
                    Spacer(Modifier.width(6.dp))
                    GlassCircleButton(icon = Play8Icons.Headphones, contentDescription = "Audio Mode", size = 36.dp, onClick = onSwitchToAudio)
                }

                // Bottom Bar with integrated controls & swipeable Speed Bar!
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE0000000))))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    // Horizontal swipe-to-adjust SPEED bar (replaces popup dialog!)
                    AnimatedVisibility(visible = speedBarOpen) {
                        AdaptiveGlassSurface(cornerRadius = 18.dp, accentBorder = true, modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Swipe to adjust speed", color = Play8TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("${String.format("%.2f", playbackSpeed)}×", color = palette.accent, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Slider(
                                    value = playbackSpeed,
                                    onValueChange = { viewModel.setPlaybackSpeed(it) },
                                    valueRange = 0.25f..4.0f,
                                    colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent, inactiveTrackColor = Color(0x33FFFFFF))
                                )
                            }
                        }
                    }

                    // Seekbar
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(formatDuration(positionMs), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Slider(
                            value = if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f,
                            onValueChange = { viewModel.seekTo((it * durationMs).toLong()) },
                            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent, inactiveTrackColor = Color(0x44FFFFFF)),
                            modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
                        )
                        Text(formatDuration(durationMs), color = Play8TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(6.dp))

                    // Unified Bold Transport & Utility Row (Speed inside bar + Single PlayMode Icon!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            GlassCircleButton(
                                icon = if (isPlaying) Play8Icons.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause", active = true, size = 44.dp, iconSize = 22.dp,
                                onClick = { viewModel.togglePlayPause() }
                            )
                            GlassCircleButton(icon = Play8Icons.SkipPrev, contentDescription = "Prev", size = 38.dp, onClick = { viewModel.playPrevious() })
                            GlassCircleButton(icon = Play8Icons.SkipNext, contentDescription = "Next", size = 38.dp, onClick = { viewModel.playNext() })
                            GlassCircleButton(icon = modeIcon, contentDescription = "Mode: ${playMode.label}", active = playMode != PlayMode.SERIAL, size = 38.dp, onClick = { viewModel.cyclePlayMode() })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            FilterPill(
                                text = "${String.format("%.2g", playbackSpeed)}×",
                                selected = speedBarOpen || playbackSpeed != 1f,
                                onClick = { speedBarOpen = !speedBarOpen }
                            )
                            FilterPill(
                                text = when {
                                    abStart != null && abEnd != null -> "A–B"
                                    abStart != null -> "A…"
                                    else -> aspectMode.label
                                },
                                selected = abStart != null,
                                onClick = {
                                    aspectIndex = (aspectIndex + 1) % AspectRatioMode.entries.size
                                    zoomScale = 1f
                                }
                            )
                            GlassCircleButton(icon = Icons.Default.Lock, contentDescription = "Lock", size = 36.dp, iconSize = 18.dp, onClick = { isLocked = true })
                            GlassCircleButton(icon = Play8Icons.PiP, contentDescription = "PiP", size = 36.dp, iconSize = 18.dp, onClick = onEnterPip)
                            GlassCircleButton(
                                icon = Play8Icons.Rotate, contentDescription = "Rotate", size = 36.dp, iconSize = 18.dp,
                                onClick = {
                                    activity?.requestedOrientation =
                                        if (activity?.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
                                            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                        else ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Resume Confirmation Dialog with "Remember my choice" checkbox
    pendingResume?.let { savedPos ->
        var rememberChoice by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { viewModel.resolveResumeChoice(false, false) },
            containerColor = palette.surface30,
            title = { Text("Resume Playback?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Continue from ${formatDuration(savedPos)}?", color = Play8TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = rememberChoice,
                            onCheckedChange = { rememberChoice = it },
                            colors = CheckboxDefaults.colors(checkedColor = palette.accent, checkmarkColor = palette.onAccent)
                        )
                        Text("Remember my choice", color = Color.White, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.resolveResumeChoice(true, rememberChoice) }) {
                    Text("Resume", color = palette.accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.resolveResumeChoice(false, rememberChoice) }) {
                    Text("Start Over", color = Play8TextSecondary)
                }
            }
        )
    }

    if (sleepDialog) {
        AlertDialog(
            onDismissRequest = { sleepDialog = false },
            containerColor = palette.surface30,
            title = { Text("Sleep Timer", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "Off", 15 to "15m", 30 to "30m", 60 to "60m").forEach { (m, label) ->
                        FilterPill(label, selected = sleepMin == m) { viewModel.setSleepTimer(m); sleepDialog = false }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { sleepDialog = false; viewModel.toggleAbPoint() }) {
                    Text(if (abStart == null) "Set A–B Point" else if (abEnd == null) "Set B End" else "Clear A–B", color = palette.accent)
                }
            }
        )
    }
}

private fun saveTextureScreenshot(context: Context, playerView: PlayerView?) {
    val tv = findTextureView(playerView)
    if (tv == null) {
        Toast.makeText(context, "Unable to capture frame", Toast.LENGTH_SHORT).show()
        return
    }
    val bmp: Bitmap = tv.bitmap ?: return
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "Play8_${System.currentTimeMillis()}.jpg")
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
    }
    val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
    if (uri != null) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        Toast.makeText(context, "Screenshot saved to Gallery!", Toast.LENGTH_SHORT).show()
    }
}

private fun findTextureView(view: View?): TextureView? {
    if (view is TextureView) return view
    if (view is ViewGroup) {
        for (i in 0 until view.childCount) {
            val found = findTextureView(view.getChildAt(i))
            if (found != null) return found
        }
    }
    return null
}
