package com.play8.videoplayer.ui.components

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.core.app.NotificationManagerCompat
import android.os.Build
import android.view.LayoutInflater
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.videoFramePercent
import com.play8.videoplayer.R
import com.play8.videoplayer.data.model.VideoFolder
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.data.model.formatFileSize
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

// Auto-adaptive frosted glass: Light & Dark aware
@Composable
fun AdaptiveGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable () -> Unit
) {
    val palette = LocalPlay8Palette.current
    val shape = RoundedCornerShape(cornerRadius)
    val rim = borderColor ?: palette.borderSubtle

    Box(
        modifier = modifier
            .shadow(12.dp, shape, ambientColor = Color.Black.copy(alpha = 0.45f), spotColor = Color.Black.copy(alpha = 0.45f))
            .clip(shape)
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(palette.surface30.copy(alpha = if (palette.isLight) 0.90f else 0.84f))
                    .blur(16.dp)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                if (palette.isLight) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.06f),
                                palette.bg60.copy(alpha = if (palette.isLight) 0.82f else 0.74f)
                            )
                        )
                    )
                    .border(1.dp, rim, shape)
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.surface30.copy(alpha = 0.96f),
                                palette.bg60.copy(alpha = 0.96f)
                            )
                        )
                    )
                    .border(1.dp, rim, shape)
            )
        }
        Box(modifier = Modifier.padding(contentPadding)) { content() }
    }
}

@Composable
fun DarkCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val palette = LocalPlay8Palette.current
    val shape = RoundedCornerShape(cornerRadius)
    val bg = if (highlighted) palette.accent.copy(alpha = 0.14f) else palette.surface30.copy(alpha = if (palette.isLight) 0.95f else 0.70f)
    val border = if (highlighted) palette.accent.copy(alpha = 0.65f) else palette.borderSubtle
    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .let { if (onClick != null) it.clickable { onClick() } else it },
        contentAlignment = Alignment.CenterStart
    ) {
        content()
    }
}

// Reference-matched sleek Album / Track card (matches 1000543710.png!)
@Composable
fun AlbumTrackCard(
    title: String,
    subtitle: String,
    artUri: String?,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
    menuContent: @Composable () -> Unit = {}
) {
    val palette = LocalPlay8Palette.current
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (highlighted) palette.accent.copy(alpha = 0.16f) else palette.surface30.copy(alpha = if (palette.isLight) 0.96f else 0.78f))
            .border(1.dp, if (highlighted) palette.accent.copy(alpha = 0.6f) else palette.borderSubtle, shape)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            AudioArtworkThumb(artUri = artUri, modifier = Modifier.size(54.dp), cornerRadius = 11.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    title,
                    color = Play8TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    color = Play8TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable { onMoreClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "More",
                        tint = Play8TextPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }
                menuContent()
            }
        }
    }
}

@Composable
fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    onClick: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                if (active) palette.accent.copy(alpha = 0.24f) else palette.surface30.copy(alpha = 0.78f)
            )
            .border(
                1.dp,
                if (active) palette.accent.copy(alpha = 0.8f) else palette.borderSubtle,
                CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) palette.accent else Play8TextPrimary,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun AccentPill(
    label: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.accent)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = palette.onAccent, modifier = Modifier.size(16.dp))
        }
        Text(label, color = palette.onAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
    }
}

@Composable
fun FilterPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) palette.accent else palette.surface30.copy(alpha = 0.75f))
            .border(
                1.dp,
                if (selected) palette.accent else palette.borderSubtle,
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) palette.onAccent else Play8TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun FastVideoThumbnail(
    uriString: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalPlay8Palette.current
    val req = remember(uriString) {
        ImageRequest.Builder(context)
            .data(uriString)
            .videoFramePercent(0.1)
            .size(320, 180)
            .allowRgb565(true)
            .build()
    }
    AsyncImage(
        model = req,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier.background(palette.surface30)
    )
}

@Composable
fun AudioArtworkThumb(
    artUri: String?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp
) {
    val palette = LocalPlay8Palette.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        if (!artUri.isNullOrBlank()) {
            AsyncImage(
                model = artUri,
                contentDescription = "Artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(Play8Icons.MusicTab, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
        }
    }
}

data class NavTab(val index: Int, val label: String, val icon: ImageVector)

// v5 Rounded-Rectangle Floating Bottom Navigation Bar (NO oversized pill!)
@Composable
fun FloatingPillBottomNav(
    tabs: List<NavTab>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    onSelect: (Int) -> Unit
) {
    val palette = LocalPlay8Palette.current
    AdaptiveGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(60.dp),
        cornerRadius = 18.dp,
        borderColor = palette.borderSubtle
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            tabs.forEach { tab ->
                val selected = tab.index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            if (selected) palette.accent.copy(alpha = 0.22f) else Color.Transparent
                        )
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) palette.accent.copy(alpha = 0.55f) else Color.Transparent,
                            shape = RoundedCornerShape(13.dp)
                        )
                        .clickable { onSelect(tab.index) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) palette.accent else Play8TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        if (selected) {
                            Text(
                                tab.label,
                                color = palette.accent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MiniNowPlayingBar(
    title: String,
    subtitle: String,
    artUri: String?,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onOpenAudio: () -> Unit,
    onClose: () -> Unit,
    onNext: () -> Unit = {},
    onPrev: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalPlay8Palette.current
    var dragX by remember { mutableStateOf(0f) }
    var dragY by remember { mutableStateOf(0f) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(palette.surface30.copy(alpha = 0.97f))
            .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .pointerInput(onOpenAudio, onNext, onPrev) {
                detectDragGestures(
                    onDragStart = { dragX = 0f; dragY = 0f },
                    onDrag = { change, drag ->
                        change.consume()
                        dragX += drag.x
                        dragY += drag.y
                    },
                    onDragEnd = {
                        when {
                            dragY < -55f && kotlin.math.abs(dragY) > kotlin.math.abs(dragX) -> onOpenAudio()
                            dragX < -75f -> onNext()
                            dragX > 75f -> onPrev()
                        }
                        dragX = 0f; dragY = 0f
                    },
                    onDragCancel = { dragX = 0f; dragY = 0f }
                )
            }
            .clickable { onOpenAudio() }
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            AudioArtworkThumb(artUri = artUri, modifier = Modifier.size(42.dp), cornerRadius = 10.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle.ifBlank { "Tap to open player" }, color = palette.accent, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier.size(34.dp).clip(CircleShape).background(palette.accent).clickable { onPlayPause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isPlaying) Play8Icons.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = palette.onAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier.size(30.dp).clip(CircleShape).background(palette.borderSubtle).clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Play8TextSecondary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun FloatingVideoPopup(
    controller: MediaController?,
    title: String,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onExpand: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPlay8Palette.current
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(-120f) }

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .width(220.dp)
            .shadow(18.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black)
            .border(1.5.dp, palette.accent.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
            .clickable { onExpand() }
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black)) {
                AndroidView(
                    factory = { ctx ->
                        (LayoutInflater.from(ctx).inflate(R.layout.play8_player_view, null, false) as PlayerView).apply {
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            player = controller
                        }
                    },
                    update = { pv -> if (pv.player !== controller) pv.player = controller },
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                        .clickable { onClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(15.dp))
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface30.copy(alpha = 0.96f))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = Play8TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier.size(26.dp).clip(CircleShape).background(palette.accent).clickable { onPlayPause() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isPlaying) Play8Icons.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = palette.onAccent,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

// Real Device Info Dialog for Videos, Audio, and Folders
@Composable
fun MediaInfoDialog(
    video: VideoItem? = null,
    folder: VideoFolder? = null,
    onDismiss: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    val dateFmt = remember { SimpleDateFormat("MMM dd, yyyy  HH:mm", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface30,
        title = { Text(if (folder != null) "Folder Info" else "Media Info", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (video != null) {
                    InfoRow("Name", video.title)
                    InfoRow("Format", video.title.substringAfterLast('.', "unknown").uppercase())
                    if (video.width > 0 && video.height > 0) InfoRow("Resolution", "${video.width} × ${video.height}")
                    InfoRow("Duration", formatDuration(video.durationMs))
                    InfoRow("Size", formatFileSize(video.sizeBytes))
                    if (video.dateAddedSec > 0L) InfoRow("Added", dateFmt.format(Date(video.dateAddedSec * 1000L)))
                    InfoRow("Path", video.path.ifBlank { video.uriString })
                } else if (folder != null) {
                    InfoRow("Name", folder.name)
                    InfoRow("Items", "${folder.count} videos")
                    InfoRow("Total Size", formatFileSize(folder.totalSizeBytes))
                    if (folder.newestDateSec > 0L) InfoRow("Latest Added", dateFmt.format(Date(folder.newestDateSec * 1000L)))
                    InfoRow("Path", folder.path)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = palette.accent, fontWeight = FontWeight.Bold) }
        }
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column {
        Text(label, color = Play8TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Text(value, color = Play8TextPrimary, fontSize = 13.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

// Real Alarm & Reminder Dialog with Date Picker, Time Picker & Built-in Ringtone Picker!
@Composable
fun SmartReminderDialog(
    initialTitle: String,
    onDismiss: () -> Unit,
    onSchedule: (title: String, note: String, triggerMs: Long, isAlarm: Boolean, ringtoneUri: String?) -> Unit
) {
    val palette = LocalPlay8Palette.current
    val context = LocalContext.current
    val notificationsEnabled = remember {
        runCatching { NotificationManagerCompat.from(context).areNotificationsEnabled() }.getOrDefault(true)
    }
    var title by remember { mutableStateOf(initialTitle) }
    var note by remember { mutableStateOf("") }
    var isAlarm by remember { mutableStateOf(true) }

    val cal = remember {
        Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 1); set(Calendar.SECOND, 0) }
    }
    var triggerMs by remember { mutableStateOf(cal.timeInMillis) }
    var ringtoneUri by remember { mutableStateOf<String?>(null) }
    var ringtoneName by remember { mutableStateOf("Default Alarm Tone") }

    val ringtoneLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri: Uri? = res.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            ringtoneUri = uri?.toString()
            ringtoneName = if (uri != null) {
                runCatching { RingtoneManager.getRingtone(context, uri)?.getTitle(context) }.getOrNull() ?: "Selected Tone"
            } else "Silent"
        }
    }

    val dateFmt = remember { SimpleDateFormat("EEE, MMM dd yyyy", Locale.getDefault()) }
    val timeFmt = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface30,
        title = { Text("Set Alarm / Reminder", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!notificationsEnabled) {
                    Text(
                        "Notifications are disabled for Play8 — enable them in phone Settings so alarms can ring.",
                        color = Color(0xFFFFB74D),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                // Date Picker Row
                DarkCard(onClick = {
                    val c = Calendar.getInstance().apply { timeInMillis = triggerMs }
                    DatePickerDialog(context, { _, y, m, d ->
                        c.set(Calendar.YEAR, y); c.set(Calendar.MONTH, m); c.set(Calendar.DAY_OF_MONTH, d)
                        triggerMs = c.timeInMillis
                    }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
                }, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Date", color = Play8TextSecondary, fontSize = 12.sp)
                        Text(dateFmt.format(Date(triggerMs)), color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Time Picker Row
                DarkCard(onClick = {
                    val c = Calendar.getInstance().apply { timeInMillis = triggerMs }
                    TimePickerDialog(context, { _, h, min ->
                        c.set(Calendar.HOUR_OF_DAY, h); c.set(Calendar.MINUTE, min); c.set(Calendar.SECOND, 0)
                        triggerMs = c.timeInMillis
                    }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false).show()
                }, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Time", color = Play8TextSecondary, fontSize = 12.sp)
                        Text(timeFmt.format(Date(triggerMs)), color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Built-in Ringtone Picker
                DarkCard(onClick = {
                    val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, if (isAlarm) RingtoneManager.TYPE_ALARM else RingtoneManager.TYPE_NOTIFICATION)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                        ringtoneUri?.let { putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(it)) }
                    }
                    runCatching { ringtoneLauncher.launch(intent) }
                }, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Ringtone", color = Play8TextSecondary, fontSize = 12.sp)
                        Text(ringtoneName, color = Play8TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Alarm Priority", color = Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (isAlarm) "Rings loudly like an alarm" else "Standard notification", color = Play8TextSecondary, fontSize = 11.sp)
                    }
                    Switch(
                        checked = isAlarm,
                        onCheckedChange = { isAlarm = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = palette.onAccent, checkedTrackColor = palette.accent)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val finalTime = if (triggerMs > System.currentTimeMillis()) triggerMs else System.currentTimeMillis() + 60_000L
                onSchedule(title.ifBlank { initialTitle }, note, finalTime, isAlarm, ringtoneUri)
            }) { Text("Save Alarm", color = palette.accent, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Play8TextSecondary) }
        }
    )
}

@Composable
fun VideoSkeletonRow() {
    val palette = LocalPlay8Palette.current
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.35f, targetValue = 0.72f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Reverse),
        label = "a"
    )
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(palette.surface30.copy(alpha = alpha)).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(120.dp).height(68.dp).clip(RoundedCornerShape(10.dp)).background(palette.borderSubtle))
        Spacer(Modifier.width(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            Box(modifier = Modifier.fillMaxWidth(0.8f).height(14.dp).clip(RoundedCornerShape(4.dp)).background(palette.borderSubtle))
            Box(modifier = Modifier.fillMaxWidth(0.45f).height(10.dp).clip(RoundedCornerShape(4.dp)).background(palette.borderSubtle))
        }
    }
}
