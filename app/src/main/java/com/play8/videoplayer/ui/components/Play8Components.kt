package com.play8.videoplayer.ui.components

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.videoFramePercent
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary

// Auto-adaptive frosted glass based on Android OS tier for smooth 60fps on every phone!
@Composable
fun AdaptiveGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    accentBorder: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalPlay8Palette.current
    val shape = RoundedCornerShape(cornerRadius)
    val fillAlpha = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> 0.72f   // Android 12+: live blur backdrop
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> 0.88f   // Android 10–11: dense frosted scrim
        else -> 0.94f                                             // Android 8–9: crisp lightweight dark glass
    }
    val borderColor = if (accentBorder) palette.accent.copy(alpha = 0.50f) else Color(0x28FFFFFF)

    Box(modifier = modifier.clip(shape)) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(palette.surface30.copy(alpha = fillAlpha))
                    .blur(18.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.surface30.copy(alpha = fillAlpha),
                                palette.bg60.copy(alpha = (fillAlpha + 0.05f).coerceAtMost(0.98f))
                            )
                        )
                    )
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(0.9.dp, borderColor, shape),
            content = content
        )
    }
}

@Composable
fun DarkCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalPlay8Palette.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.surface30.copy(alpha = 0.55f))
            .border(0.8.dp, Color(0x1DFFFFFF), shape)
            .let { if (onClick != null) it.clickable { onClick() } else it },
        content = content
    )
}

@Composable
fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp
) {
    val palette = LocalPlay8Palette.current
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (active) palette.accent else palette.surface30.copy(alpha = 0.80f))
            .border(
                width = if (active) 0.dp else 0.9.dp,
                color = if (active) Color.Transparent else Color(0x28FFFFFF),
                shape = CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) palette.onAccent else Play8TextPrimary,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun AccentPill(
    text: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(palette.accent)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = palette.onAccent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, color = palette.onAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun FilterPill(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) palette.accent else palette.surface30.copy(alpha = 0.72f))
            .border(0.8.dp, if (selected) palette.accent else Color(0x22FFFFFF), shape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) palette.onAccent else Play8TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// Fast downscaled video thumbnail (RGB_565 + 320x180 + 10% frame!)
@Composable
fun FastVideoThumbnail(
    uriString: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalPlay8Palette.current
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(uriString)
            .size(320, 180)
            .videoFramePercent(0.1)
            .memoryCacheKey("thumb_${uriString}")
            .diskCacheKey("thumb_${uriString}")
            .build(),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier.background(palette.surface30)
    )
}

data class NavTab(val index: Int, val label: String, val icon: ImageVector)

@Composable
fun FloatingPillBottomNav(
    tabs: List<NavTab>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPlay8Palette.current
    AdaptiveGlassSurface(
        cornerRadius = 34.dp,
        accentBorder = false,
        modifier = modifier
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEach { tab ->
                val selected = tab.index == selectedIndex
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(26.dp))
                        .background(if (selected) palette.accent.copy(alpha = 0.20f) else Color.Transparent)
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) palette.accent else Color.Transparent,
                            shape = RoundedCornerShape(26.dp)
                        )
                        .clickable { onSelect(tab.index) }
                        .padding(horizontal = if (selected) 18.dp else 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) palette.accent else Play8TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    if (selected) {
                        Spacer(Modifier.width(7.dp))
                        Text(tab.label, color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun MiniNowPlayingBar(
    title: String,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onOpenAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPlay8Palette.current
    AdaptiveGlassSurface(
        cornerRadius = 18.dp,
        accentBorder = true,
        modifier = modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .clickable { onOpenAudio() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.accent.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Play8Icons.Headphones, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("Playing in background • Tap to open", color = palette.accent, fontSize = 10.sp)
            }
            GlassCircleButton(
                icon = if (isPlaying) Play8Icons.Pause else Icons.Default.PlayArrow,
                contentDescription = "Play/Pause",
                active = true,
                size = 34.dp,
                iconSize = 18.dp,
                onClick = onPlayPause
            )
        }
    }
}

@Composable
fun VideoSkeletonRow() {
    val palette = LocalPlay8Palette.current
    val transition = rememberInfiniteTransition(label = "sk")
    val x by transition.animateFloat(
        initialValue = -300f, targetValue = 900f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart),
        label = "sk_x"
    )
    val brush = Brush.linearGradient(
        listOf(palette.surface30.copy(alpha = 0.3f), palette.surface30.copy(alpha = 0.7f), palette.surface30.copy(alpha = 0.3f)),
        start = Offset(x, 0f), end = Offset(x + 280f, 160f)
    )
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(width = 104.dp, height = 62.dp).clip(RoundedCornerShape(12.dp)).background(brush))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.fillMaxWidth(0.75f).height(13.dp).clip(RoundedCornerShape(6.dp)).background(brush))
            Box(modifier = Modifier.fillMaxWidth(0.45f).height(10.dp).clip(RoundedCornerShape(6.dp)).background(brush))
        }
    }
}
