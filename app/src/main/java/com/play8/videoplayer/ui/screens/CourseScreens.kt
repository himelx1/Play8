package com.play8.videoplayer.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.play8.videoplayer.data.db.CourseLectureEntity
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.ui.components.AccentPill
import com.play8.videoplayer.ui.components.DarkCard
import com.play8.videoplayer.ui.components.FastVideoThumbnail
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8Danger
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CourseEditorScreen(
    video: VideoItem,
    viewModel: Play8ViewModel,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalPlay8Palette.current
    val minCourseMs = 30 * 60_000L
    val isValidDuration = video.durationMs >= minCourseMs

    var courseTitle by remember { mutableStateOf(video.title.substringBeforeLast('.')) }
    var coverUri by remember { mutableStateOf<String?>(null) }
    var mode by remember { mutableIntStateOf(0) }
    var lectureMinutes by remember { mutableStateOf("20") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var deadlineAtMs by remember { mutableLongStateOf(0L) }

    val customChapters = remember { mutableStateListOf<Triple<String, Long, Long>>() }
    var chTitle by remember { mutableStateOf("") }
    var chStartMin by remember { mutableStateOf("0") }
    var chEndMin by remember { mutableStateOf("15") }

    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            coverUri = uri.toString()
        }
    }

    val dateFmt = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    BackHandler { onBack() }

    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassCircleButton(Icons.Default.ArrowBack, "Back", size = 38.dp) { onBack() }
            Spacer(Modifier.width(12.dp))
            Text("Create Course", color = Play8TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }

        if (!isValidDuration) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Play8Icons.Course, null, tint = Play8Danger, modifier = Modifier.size(44.dp))
                        Text("Video too short for a Course", color = Play8TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Courses require a video at least 30 minutes long. This video is ${formatDuration(video.durationMs)}. You can still set a Watch Reminder instead.", color = Play8TextSecondary, fontSize = 13.sp)
                        AccentPill(label = "Go Back") { onBack() }
                    }
                }
            }
            return@Column
        }

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (coverUri != null) {
                            AsyncImage(model = coverUri, contentDescription = "Cover", contentScale = ContentScale.Crop, modifier = Modifier.width(96.dp).height(56.dp).clip(RoundedCornerShape(10.dp)))
                        } else {
                            FastVideoThumbnail(video.uriString, video.title, Modifier.width(96.dp).height(56.dp).clip(RoundedCornerShape(10.dp)))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(video.title, color = Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Duration: ${formatDuration(video.durationMs)}", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        FilterPill("Cover", selected = coverUri != null) { coverPicker.launch(arrayOf("image/*")) }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = courseTitle,
                    onValueChange = { courseTitle = it },
                    label = { Text("Course Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Completion Alarm", color = Play8TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                if (deadlineAtMs > 0L) dateFmt.format(Date(deadlineAtMs)) else "No reminder set",
                                color = if (deadlineAtMs > 0L) palette.accent else Play8TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        FilterPill("Pick Date", selected = deadlineAtMs > 0L) {
                            val cal = Calendar.getInstance()
                            DatePickerDialog(context, { _, y, m, d ->
                                TimePickerDialog(context, { _, h, min ->
                                    cal.set(y, m, d, h, min, 0)
                                    deadlineAtMs = cal.timeInMillis
                                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show()
                            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterPill("Fixed Duration", selected = mode == 0) { mode = 0; errorMsg = null }
                    FilterPill("Custom Chapters", selected = mode == 1) { mode = 1; errorMsg = null }
                }
            }

            if (mode == 0) {
                item {
                    OutlinedTextField(
                        value = lectureMinutes,
                        onValueChange = { lectureMinutes = it.filter(Char::isDigit) },
                        label = { Text("Minutes per lecture") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    val m = lectureMinutes.toIntOrNull() ?: 0
                    if (m > 0) {
                        val estCount = ((video.durationMs / 60_000L) + m - 1) / m
                        Text("Creates ~$estCount sequential clipped lectures.", color = Play8TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            } else {
                item {
                    DarkCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = chTitle, onValueChange = { chTitle = it }, label = { Text("Chapter Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = chStartMin, onValueChange = { chStartMin = it.filter(Char::isDigit) }, label = { Text("Start min") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = chEndMin, onValueChange = { chEndMin = it.filter(Char::isDigit) }, label = { Text("End min") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            FilterPill("+ Add Chapter", selected = true) {
                                val s = (chStartMin.toLongOrNull() ?: 0L) * 60_000L
                                val e = (chEndMin.toLongOrNull() ?: 0L) * 60_000L
                                if (e <= s || e > video.durationMs + 60_000L) {
                                    errorMsg = "End must be after start and within video length."
                                } else {
                                    errorMsg = null
                                    customChapters.add(Triple(chTitle.ifBlank { "Chapter ${customChapters.size + 1}" }, s, e.coerceAtMost(video.durationMs)))
                                    chTitle = ""
                                    chStartMin = (e / 60_000L).toString()
                                    chEndMin = ((e / 60_000L) + 15L).toString()
                                }
                            }
                        }
                    }
                }
                itemsIndexed(customChapters) { idx, (t, s, e) ->
                    DarkCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${idx + 1}. $t (${formatDuration(s)}–${formatDuration(e)})", color = Play8TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            GlassCircleButton(Icons.Default.Delete, "Remove", size = 30.dp, iconSize = 15.dp) { customChapters.removeAt(idx) }
                        }
                    }
                }
            }

            errorMsg?.let { err ->
                item { Text(err, color = Play8Danger, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            }

            item {
                AccentPill(label = "Save Course", icon = Play8Icons.Course, modifier = Modifier.fillMaxWidth()) {
                    if (mode == 0) {
                        val m = lectureMinutes.toIntOrNull() ?: 0
                        if (m < 1 || m > 240) { errorMsg = "Enter 1–240 minutes per lecture."; return@AccentPill }
                        viewModel.createFixedCourse(video, courseTitle, m, deadlineAtMs, coverUri)
                        Toast.makeText(context, "Course created!", Toast.LENGTH_SHORT).show()
                        onSaved()
                    } else {
                        if (customChapters.isEmpty()) { errorMsg = "Add at least 1 chapter."; return@AccentPill }
                        viewModel.createCustomCourse(video, courseTitle, customChapters.toList(), deadlineAtMs, coverUri)
                        Toast.makeText(context, "Course created!", Toast.LENGTH_SHORT).show()
                        onSaved()
                    }
                }
            }
        }
    }
}

@Composable
fun CourseDetailScreen(
    courseId: Long,
    viewModel: Play8ViewModel,
    onPlayLecture: (VideoItem, CourseLectureEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalPlay8Palette.current
    val courses by viewModel.courses.collectAsState()
    val allLectures by viewModel.allLectures.collectAsState()
    val course = courses.firstOrNull { it.id == courseId }
    val lectures = remember(allLectures, courseId) { allLectures.filter { it.courseId == courseId }.sortedBy { it.orderIndex } }
    val completedCount = lectures.count { it.completed }
    val progress = if (lectures.isNotEmpty()) completedCount.toFloat() / lectures.size else 0f
    var moreOpen by remember { mutableStateOf(false) }

    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && course != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            viewModel.updateCourseCover(course.id, uri.toString())
        }
    }

    BackHandler { onBack() }

    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassCircleButton(Icons.Default.ArrowBack, "Back", size = 38.dp) { onBack() }
            Spacer(Modifier.width(12.dp))
            Text(course?.title ?: "Course", color = Play8TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (course != null) {
                Box {
                    GlassCircleButton(Icons.Default.MoreVert, "More", size = 36.dp) { moreOpen = true }
                    DropdownMenu(expanded = moreOpen, onDismissRequest = { moreOpen = false }, modifier = Modifier.background(palette.surface30)) {
                        DropdownMenuItem(
                            text = { Text("Change Cover", color = Play8TextPrimary) },
                            leadingIcon = { Icon(Play8Icons.ImageArt, null, tint = palette.accent, modifier = Modifier.size(18.dp)) },
                            onClick = { moreOpen = false; coverPicker.launch(arrayOf("image/*")) }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete Course", color = Play8Danger) },
                            leadingIcon = { Icon(Icons.Default.Delete, null, tint = Play8Danger, modifier = Modifier.size(18.dp)) },
                            onClick = { moreOpen = false; viewModel.deleteCourse(course); onBack() }
                        )
                    }
                }
            }
        }

        if (course != null) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!course.coverUri.isNullOrBlank()) {
                    AsyncImage(
                        model = course.coverUri,
                        contentDescription = "Course Cover",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(16.dp))
                    )
                }
                Text("$completedCount / ${lectures.size} lectures completed (${(progress * 100).toInt()}%)", color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(palette.surface30)) {
                    Box(modifier = Modifier.fillMaxWidth(progress).height(8.dp).clip(RoundedCornerShape(4.dp)).background(palette.accent))
                }
            }
        }

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(lectures, key = { _, l -> l.id }) { idx, lec ->
                val unlocked = idx == 0 || lectures[idx - 1].completed
                val clipDur = (lec.endMs - lec.startMs).coerceAtLeast(1000L)
                DarkCard(
                    modifier = Modifier.fillMaxWidth(),
                    highlighted = unlocked && !lec.completed,
                    onClick = if (unlocked && course != null) {
                        {
                            val v = VideoItem(course.id, lec.title, course.sourceUri, "", "Course", "", course.totalDurationMs, 0L, 0, 0, 0L)
                            onPlayLecture(v, lec)
                        }
                    } else null
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(if (lec.completed) palette.accent else if (unlocked) palette.accent.copy(alpha = 0.2f) else palette.surface30),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                lec.completed -> Icon(Icons.Default.Check, null, tint = palette.onAccent, modifier = Modifier.size(18.dp))
                                unlocked -> Text("${idx + 1}", color = palette.accent, fontWeight = FontWeight.ExtraBold)
                                else -> Icon(Icons.Default.Lock, null, tint = Play8TextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(lec.title, color = if (unlocked) Play8TextPrimary else Play8TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Length: ${formatDuration(clipDur)} (${formatDuration(lec.startMs)}–${formatDuration(lec.endMs)})", color = Play8TextSecondary, fontSize = 11.sp)
                        }
                        if (unlocked) {
                            FilterPill(if (lec.completed) "Done" else "Mark Done", selected = lec.completed) {
                                viewModel.setLectureCompleted(lec.id, !lec.completed)
                            }
                        }
                    }
                }
            }
        }
    }
}
