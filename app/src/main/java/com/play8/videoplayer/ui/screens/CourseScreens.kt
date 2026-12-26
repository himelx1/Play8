package com.play8.videoplayer.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.ui.components.DarkCard
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel

@Composable
fun CreateCourseDialog(
    video: VideoItem,
    onDismiss: () -> Unit,
    onCreateFixed: (String, Int) -> Unit,
    onCreateCustom: (String, List<Triple<String, Long, Long>>) -> Unit
) {
    val palette = LocalPlay8Palette.current
    var courseTitle by remember { mutableStateOf(video.title.substringBeforeLast('.')) }
    var fixedMode by remember { mutableStateOf(true) }
    var minutesStr by remember { mutableStateOf("30") }
    var customChapterTitle by remember { mutableStateOf("Chapter 1") }
    var customStartMin by remember { mutableStateOf("0") }
    var customEndMin by remember { mutableStateOf("15") }
    var customList by remember { mutableStateOf<List<Triple<String, Long, Long>>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface30,
        title = { Text("Create Course", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = courseTitle, onValueChange = { courseTitle = it }, label = { Text("Course Title") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterPill("Fixed Duration", selected = fixedMode) { fixedMode = true; error = null }
                    FilterPill("Custom Chapters", selected = !fixedMode) { fixedMode = false; error = null }
                }
                if (fixedMode) {
                    OutlinedTextField(value = minutesStr, onValueChange = { if (it.all(Char::isDigit)) minutesStr = it }, label = { Text("Minutes per lecture") }, singleLine = true)
                } else {
                    OutlinedTextField(value = customChapterTitle, onValueChange = { customChapterTitle = it }, label = { Text("Chapter title") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = customStartMin, onValueChange = { if (it.all(Char::isDigit)) customStartMin = it }, label = { Text("Start (m)") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = customEndMin, onValueChange = { if (it.all(Char::isDigit)) customEndMin = it }, label = { Text("End (m)") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    FilterPill("+ Add Chapter (${customList.size})", selected = false) {
                        val s = (customStartMin.toLongOrNull() ?: 0L) * 60_000L
                        val e = (customEndMin.toLongOrNull() ?: 0L) * 60_000L
                        if (e <= s) error = "End must be after Start"
                        else {
                            customList = customList + Triple(customChapterTitle, s, e)
                            customStartMin = (e / 60_000L).toString()
                            customEndMin = ((e / 60_000L) + 15).toString()
                            customChapterTitle = "Chapter ${customList.size + 1}"
                            error = null
                        }
                    }
                }
                error?.let { Text(it, color = Color(0xFFFF5252), fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (fixedMode) {
                    val m = minutesStr.toIntOrNull() ?: 0
                    if (m <= 0) error = "Enter valid minutes > 0"
                    else { onCreateFixed(courseTitle, m); onDismiss() }
                } else {
                    if (customList.isEmpty()) error = "Add at least one chapter"
                    else { onCreateCustom(courseTitle, customList); onDismiss() }
                }
            }) { Text("Create", color = palette.accent, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Play8TextSecondary) } }
    )
}

@Composable
fun ReminderDialog(
    defaultTitle: String,
    onDismiss: () -> Unit,
    onSave: (title: String, note: String, minutes: Int, isAlarm: Boolean) -> Unit
) {
    val palette = LocalPlay8Palette.current
    var note by remember { mutableStateOf("Time to continue watching $defaultTitle") }
    var minutes by remember { mutableStateOf("30") }
    var isAlarm by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface30,
        title = { Text("Watch Reminder / Alarm", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") })
                OutlinedTextField(value = minutes, onValueChange = { if (it.all(Char::isDigit)) minutes = it }, label = { Text("Remind after (minutes)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterPill("Notification", selected = !isAlarm) { isAlarm = false }
                    FilterPill("Alarm", selected = isAlarm) { isAlarm = true }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val m = (minutes.toIntOrNull() ?: 30).coerceAtLeast(1)
                onSave(defaultTitle, note, m, isAlarm)
                onDismiss()
            }) { Text("Schedule", color = palette.accent, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Play8TextSecondary) } }
    )
}

@Composable
fun CourseDetailScreen(
    courseId: Long,
    viewModel: Play8ViewModel,
    onPlayLecture: (VideoItem, Long) -> Unit,
    onScheduleReminder: (String) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    val courses by viewModel.courses.collectAsState()
    val allLectures by viewModel.allLectures.collectAsState()
    val course = courses.firstOrNull { it.id == courseId } ?: run { onBack(); return }
    val lectures = allLectures.filter { it.courseId == courseId }
    val done = lectures.count { it.completed }
    val progress = if (lectures.isNotEmpty()) done.toFloat() / lectures.size else 0f

    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircleButton(Icons.Default.ArrowBack, "Back", onClick = onBack, size = 38.dp)
            Spacer(Modifier.width(12.dp))
            Text(course.title, color = Play8TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            GlassCircleButton(Icons.Default.Delete, "Delete Course", size = 36.dp) {
                viewModel.deleteCourse(course); onBack()
            }
        }
        Column(modifier = Modifier.padding(horizontal = 18.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("$done / ${lectures.size} completed", color = palette.accent, fontWeight = FontWeight.Bold)
                FilterPill("Set Reminder", selected = false) { onScheduleReminder(course.title) }
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp)),
                color = palette.accent, trackColor = Color(0x33FFFFFF)
            )
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(lectures, key = { _, l -> l.id }) { idx, lecture ->
                val unlocked = idx == 0 || lectures.getOrNull(idx - 1)?.completed == true
                DarkCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = if (unlocked) {
                        {
                            val v = VideoItem(course.id, "${course.title} • ${lecture.title}", course.sourceUri, "", "Course", "course", course.totalDurationMs, 0L, 0, 0, course.createdAt / 1000L)
                            onPlayLecture(v, lecture.startMs)
                        }
                    } else null
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
                                .background(if (unlocked) palette.accent.copy(alpha = 0.20f) else Color(0x22FFFFFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                when { lecture.completed -> Icons.Default.Check; unlocked -> Icons.Default.Check; else -> Icons.Default.Lock },
                                null, tint = if (unlocked) palette.accent else Play8TextSecondary, modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(lecture.title, color = if (unlocked) Play8TextPrimary else Play8TextSecondary, fontWeight = FontWeight.Bold)
                            Text("${formatDuration(lecture.startMs)} – ${formatDuration(lecture.endMs)}", color = Play8TextSecondary, fontSize = 11.sp)
                        }
                        if (unlocked) {
                            Checkbox(
                                checked = lecture.completed,
                                onCheckedChange = { viewModel.setLectureCompleted(lecture.id, it) },
                                colors = CheckboxDefaults.colors(checkedColor = palette.accent, checkmarkColor = palette.onAccent)
                            )
                        }
                    }
                }
            }
        }
    }
}
