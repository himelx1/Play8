package com.play8.videoplayer.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object Play8Icons {
    private fun v(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply(block).build()

    val VideoTab by lazy { v("VideoTab") {
        path(fill = SolidColor(Color.White)) {
            moveTo(4f, 4f); horizontalLineTo(20f); curveTo(21.1f, 4f, 22f, 4.9f, 22f, 6f)
            verticalLineTo(18f); curveTo(22f, 19.1f, 21.1f, 20f, 20f, 20f)
            horizontalLineTo(4f); curveTo(2.9f, 20f, 2f, 19.1f, 2f, 18f)
            verticalLineTo(6f); curveTo(2f, 4.9f, 2.9f, 4f, 4f, 4f); close()
            moveTo(10f, 8.2f); verticalLineTo(15.8f); lineTo(16.5f, 12f); close()
        }
    } }

    val MusicTab by lazy { v("MusicTab") {
        path(fill = SolidColor(Color.White)) {
            moveTo(12f, 3f); verticalLineTo(13.55f)
            curveTo(11.41f, 13.21f, 10.73f, 13f, 10f, 13f)
            curveTo(7.79f, 13f, 6f, 14.79f, 6f, 17f)
            curveTo(6f, 19.21f, 7.79f, 21f, 10f, 21f)
            curveTo(12.21f, 21f, 14f, 19.21f, 14f, 17f)
            verticalLineTo(7f); horizontalLineTo(19f); verticalLineTo(3f); close()
        }
    } }

    val Pause by lazy { v("Pause") {
        path(fill = SolidColor(Color.White)) {
            moveTo(5.5f, 4.5f); horizontalLineTo(10f); verticalLineTo(19.5f); horizontalLineTo(5.5f); close()
            moveTo(14f, 4.5f); horizontalLineTo(18.5f); verticalLineTo(19.5f); horizontalLineTo(14f); close()
        }
    } }

    val SkipNext by lazy { v("SkipNext") {
        path(fill = SolidColor(Color.White)) {
            moveTo(5f, 18.5f); lineTo(14.5f, 12f); lineTo(5f, 5.5f); close()
            moveTo(16f, 5.5f); horizontalLineTo(19f); verticalLineTo(18.5f); horizontalLineTo(16f); close()
        }
    } }

    val SkipPrev by lazy { v("SkipPrev") {
        path(fill = SolidColor(Color.White)) {
            moveTo(5f, 5.5f); horizontalLineTo(8f); verticalLineTo(18.5f); horizontalLineTo(5f); close()
            moveTo(19f, 5.5f); lineTo(9.5f, 12f); lineTo(19f, 18.5f); close()
        }
    } }

    val FastForward by lazy { v("FastForward") {
        path(fill = SolidColor(Color.White)) {
            moveTo(3f, 18.5f); lineTo(12f, 12f); lineTo(3f, 5.5f); close()
            moveTo(12.5f, 5.5f); verticalLineTo(18.5f); lineTo(21.5f, 12f); close()
        }
    } }

    val FastRewind by lazy { v("FastRewind") {
        path(fill = SolidColor(Color.White)) {
            moveTo(11.5f, 18.5f); verticalLineTo(5.5f); lineTo(2.5f, 12f); close()
            moveTo(12f, 12f); lineTo(21f, 18.5f); verticalLineTo(5.5f); close()
        }
    } }

    val Folder by lazy { v("Folder") {
        path(fill = SolidColor(Color.White)) {
            moveTo(10f, 4f); horizontalLineTo(4f); curveTo(2.9f, 4f, 2f, 4.9f, 2f, 6f)
            verticalLineTo(18f); curveTo(2f, 19.1f, 2.9f, 20f, 4f, 20f)
            horizontalLineTo(20f); curveTo(21.1f, 20f, 22f, 19.1f, 22f, 18f)
            verticalLineTo(8f); curveTo(22f, 6.9f, 21.1f, 6f, 20f, 6f); horizontalLineTo(12f); close()
        }
    } }

    val Shuffle by lazy { v("Shuffle") {
        path(fill = SolidColor(Color.White)) {
            moveTo(10.5f, 9f); lineTo(5f, 3.5f); lineTo(3.5f, 5f); lineTo(9f, 10.5f); close()
            moveTo(14.5f, 3.5f); lineTo(16.6f, 5.6f); lineTo(3.5f, 18.7f); lineTo(5f, 20.2f)
            lineTo(18.1f, 7.1f); lineTo(20.5f, 9.5f); verticalLineTo(3.5f); close()
            moveTo(14.8f, 13.4f); lineTo(13.3f, 14.9f); lineTo(16.5f, 18.1f)
            lineTo(14.5f, 20.2f); horizontalLineTo(20.5f); verticalLineTo(14.2f); lineTo(18.1f, 16.6f); close()
        }
    } }

    val Repeat by lazy { v("Repeat") {
        path(fill = SolidColor(Color.White)) {
            moveTo(7f, 6.5f); horizontalLineTo(17f); verticalLineTo(10f); lineTo(21.5f, 5.5f)
            lineTo(17f, 1f); verticalLineTo(4.5f); horizontalLineTo(4.5f); verticalLineTo(11f); horizontalLineTo(7f); close()
            moveTo(17f, 17.5f); horizontalLineTo(7f); verticalLineTo(14f); lineTo(2.5f, 18.5f)
            lineTo(7f, 23f); verticalLineTo(19.5f); horizontalLineTo(19.5f); verticalLineTo(13f); horizontalLineTo(17f); close()
        }
    } }

    val Serial by lazy { v("Serial") {
        path(fill = SolidColor(Color.White)) {
            moveTo(3f, 5.5f); horizontalLineTo(15f); verticalLineTo(8f); horizontalLineTo(3f); close()
            moveTo(3f, 10.5f); horizontalLineTo(15f); verticalLineTo(13f); horizontalLineTo(3f); close()
            moveTo(3f, 15.5f); horizontalLineTo(11f); verticalLineTo(18f); horizontalLineTo(3f); close()
            moveTo(15.5f, 13f); verticalLineTo(20f); lineTo(21.5f, 16.5f); close()
        }
    } }

    val Grid by lazy { v("Grid") {
        path(fill = SolidColor(Color.White)) {
            moveTo(3f, 3f); horizontalLineTo(11f); verticalLineTo(11f); horizontalLineTo(3f); close()
            moveTo(13f, 3f); horizontalLineTo(21f); verticalLineTo(11f); horizontalLineTo(13f); close()
            moveTo(3f, 13f); horizontalLineTo(11f); verticalLineTo(21f); horizontalLineTo(3f); close()
            moveTo(13f, 13f); horizontalLineTo(21f); verticalLineTo(21f); horizontalLineTo(13f); close()
        }
    } }

    val ListView by lazy { v("ListView") {
        path(fill = SolidColor(Color.White)) {
            moveTo(3f, 5f); horizontalLineTo(21f); verticalLineTo(8.2f); horizontalLineTo(3f); close()
            moveTo(3f, 10.4f); horizontalLineTo(21f); verticalLineTo(13.6f); horizontalLineTo(3f); close()
            moveTo(3f, 15.8f); horizontalLineTo(21f); verticalLineTo(19f); horizontalLineTo(3f); close()
        }
    } }

    val Sort by lazy { v("Sort") {
        path(fill = SolidColor(Color.White)) {
            moveTo(7.5f, 4f); lineTo(3f, 8.5f); horizontalLineTo(6.2f); verticalLineTo(19f); horizontalLineTo(8.8f)
            verticalLineTo(8.5f); horizontalLineTo(12f); close()
            moveTo(16.5f, 20f); lineTo(21f, 15.5f); horizontalLineTo(17.8f); verticalLineTo(5f); horizontalLineTo(15.2f)
            verticalLineTo(15.5f); horizontalLineTo(12f); close()
        }
    } }

    val Headphones by lazy { v("Headphones") {
        path(fill = SolidColor(Color.White)) {
            moveTo(12f, 2.5f); curveTo(6.8f, 2.5f, 2.5f, 6.8f, 2.5f, 12f); verticalLineTo(19f)
            curveTo(2.5f, 20.4f, 3.6f, 21.5f, 5f, 21.5f); horizontalLineTo(8.5f); verticalLineTo(13f)
            horizontalLineTo(5f); verticalLineTo(12f); curveTo(5f, 8.1f, 8.1f, 5f, 12f, 5f)
            curveTo(15.9f, 5f, 19f, 8.1f, 19f, 12f); verticalLineTo(13f); horizontalLineTo(15.5f)
            verticalLineTo(21.5f); horizontalLineTo(19f); curveTo(20.4f, 21.5f, 21.5f, 20.4f, 21.5f, 19f)
            verticalLineTo(12f); curveTo(21.5f, 6.8f, 17.2f, 2.5f, 12f, 2.5f); close()
        }
    } }

    val Volume by lazy { v("Volume") {
        path(fill = SolidColor(Color.White)) {
            moveTo(3f, 8.5f); verticalLineTo(15.5f); horizontalLineTo(7f); lineTo(12.5f, 20.5f); verticalLineTo(3.5f); lineTo(7f, 8.5f); close()
            moveTo(16.5f, 12f); curveTo(16.5f, 10f, 15.5f, 8.4f, 14f, 7.6f); verticalLineTo(16.4f); curveTo(15.5f, 15.6f, 16.5f, 14f, 16.5f, 12f); close()
        }
    } }

    val Brightness by lazy { v("Brightness") {
        path(fill = SolidColor(Color.White)) {
            moveTo(12f, 6.8f); curveTo(9.1f, 6.8f, 6.8f, 9.1f, 6.8f, 12f); curveTo(6.8f, 14.9f, 9.1f, 17.2f, 12f, 17.2f)
            curveTo(14.9f, 17.2f, 17.2f, 14.9f, 17.2f, 12f); curveTo(17.2f, 9.1f, 14.9f, 6.8f, 12f, 6.8f); close()
            moveTo(10.8f, 1.5f); horizontalLineTo(13.2f); verticalLineTo(5f); horizontalLineTo(10.8f); close()
            moveTo(10.8f, 19f); horizontalLineTo(13.2f); verticalLineTo(22.5f); horizontalLineTo(10.8f); close()
            moveTo(1.5f, 10.8f); horizontalLineTo(5f); verticalLineTo(13.2f); horizontalLineTo(1.5f); close()
            moveTo(19f, 10.8f); horizontalLineTo(22.5f); verticalLineTo(13.2f); horizontalLineTo(19f); close()
        }
    } }

    val Subtitles by lazy { v("Subtitles") {
        path(fill = SolidColor(Color.White)) {
            moveTo(20f, 4f); horizontalLineTo(4f); curveTo(2.9f, 4f, 2f, 4.9f, 2f, 6f); verticalLineTo(18f)
            curveTo(2f, 19.1f, 2.9f, 20f, 4f, 20f); horizontalLineTo(20f); curveTo(21.1f, 20f, 22f, 19.1f, 22f, 18f)
            verticalLineTo(6f); curveTo(22f, 4.9f, 21.1f, 4f, 20f, 4f); close()
            moveTo(4.5f, 12f); horizontalLineTo(9f); verticalLineTo(14f); horizontalLineTo(4.5f); close()
            moveTo(14f, 17.5f); horizontalLineTo(4.5f); verticalLineTo(15.5f); horizontalLineTo(14f); close()
            moveTo(19.5f, 17.5f); horizontalLineTo(16f); verticalLineTo(15.5f); horizontalLineTo(19.5f); close()
            moveTo(19.5f, 14f); horizontalLineTo(11f); verticalLineTo(12f); horizontalLineTo(19.5f); close()
        }
    } }

    val PiP by lazy { v("PiP") {
        path(fill = SolidColor(Color.White)) {
            moveTo(19.5f, 11f); horizontalLineTo(11f); verticalLineTo(17.5f); horizontalLineTo(19.5f); close()
            moveTo(21f, 3f); horizontalLineTo(3f); curveTo(1.9f, 3f, 1f, 3.9f, 1f, 5f); verticalLineTo(19f)
            curveTo(1f, 20.1f, 1.9f, 21f, 3f, 21f); horizontalLineTo(21f); curveTo(22.1f, 21f, 23f, 20.1f, 23f, 19f)
            verticalLineTo(5f); curveTo(23f, 3.9f, 22.1f, 3f, 21f, 3f); close()
            moveTo(20.5f, 18.5f); horizontalLineTo(3.5f); verticalLineTo(5.5f); horizontalLineTo(20.5f); close()
        }
    } }

    val Rotate by lazy { v("Rotate") {
        path(fill = SolidColor(Color.White)) {
            moveTo(16.5f, 2.5f); curveTo(19.7f, 4.1f, 22f, 7.2f, 22.4f, 11f); horizontalLineTo(24f)
            curveTo(23.4f, 4.8f, 18.3f, 0f, 12f, 0f); lineTo(11.3f, 0.03f); lineTo(15.2f, 3.8f); close()
            moveTo(7.5f, 21.5f); curveTo(4.3f, 19.9f, 2f, 16.8f, 1.6f, 13f); horizontalLineTo(0f)
            curveTo(0.6f, 19.2f, 5.7f, 24f, 12f, 24f); lineTo(12.7f, 23.97f); lineTo(8.8f, 20.2f); close()
            moveTo(10.2f, 6.2f); lineTo(17.8f, 13.8f); lineTo(13.8f, 17.8f); lineTo(6.2f, 10.2f); close()
        }
    } }

    val Link by lazy { v("Link") {
        path(fill = SolidColor(Color.White)) {
            moveTo(4f, 12f); curveTo(4f, 10.2f, 5.4f, 8.8f, 7.2f, 8.8f); horizontalLineTo(11f); verticalLineTo(6.6f)
            horizontalLineTo(7.2f); curveTo(4.2f, 6.6f, 1.8f, 9f, 1.8f, 12f); curveTo(1.8f, 15f, 4.2f, 17.4f, 7.2f, 17.4f)
            horizontalLineTo(11f); verticalLineTo(15.2f); horizontalLineTo(7.2f); curveTo(5.4f, 15.2f, 4f, 13.8f, 4f, 12f); close()
            moveTo(8f, 13.2f); horizontalLineTo(16f); verticalLineTo(10.8f); horizontalLineTo(8f); close()
            moveTo(16.8f, 6.6f); horizontalLineTo(13f); verticalLineTo(8.8f); horizontalLineTo(16.8f)
            curveTo(18.6f, 8.8f, 20f, 10.2f, 20f, 12f); curveTo(20f, 13.8f, 18.6f, 15.2f, 16.8f, 15.2f)
            horizontalLineTo(13f); verticalLineTo(17.4f); horizontalLineTo(16.8f)
            curveTo(19.8f, 17.4f, 22.2f, 15f, 22.2f, 12f); curveTo(22.2f, 9f, 19.8f, 6.6f, 16.8f, 6.6f); close()
        }
    } }

    val Camera by lazy { v("Camera") {
        path(fill = SolidColor(Color.White)) {
            moveTo(9f, 3f); lineTo(7.17f, 5f); horizontalLineTo(4f); curveTo(2.9f, 5f, 2f, 5.9f, 2f, 7f)
            verticalLineTo(19f); curveTo(2f, 20.1f, 2.9f, 21f, 4f, 21f); horizontalLineTo(20f)
            curveTo(21.1f, 21f, 22f, 20.1f, 22f, 19f); verticalLineTo(7f); curveTo(22f, 5.9f, 21.1f, 5f, 20f, 5f)
            horizontalLineTo(16.83f); lineTo(15f, 3f); close()
            moveTo(12f, 17.5f); curveTo(9.5f, 17.5f, 7.5f, 15.5f, 7.5f, 13f)
            curveTo(7.5f, 10.5f, 9.5f, 8.5f, 12f, 8.5f); curveTo(14.5f, 8.5f, 16.5f, 10.5f, 16.5f, 13f)
            curveTo(16.5f, 15.5f, 14.5f, 17.5f, 12f, 17.5f); close()
        }
    } }

    val Timer by lazy { v("Timer") {
        path(fill = SolidColor(Color.White)) {
            moveTo(9f, 1f); horizontalLineTo(15f); verticalLineTo(3.2f); horizontalLineTo(9f); close()
            moveTo(12f, 4.5f); curveTo(7f, 4.5f, 3f, 8.5f, 3f, 13.5f); curveTo(3f, 18.5f, 7f, 22.5f, 12f, 22.5f)
            curveTo(17f, 22.5f, 21f, 18.5f, 21f, 13.5f); curveTo(21f, 8.5f, 17f, 4.5f, 12f, 4.5f); close()
            moveTo(11f, 8f); horizontalLineTo(13.2f); verticalLineTo(14f); lineTo(16.5f, 16f)
            lineTo(15.3f, 17.8f); lineTo(11f, 15.2f); close()
        }
    } }

    val Palette by lazy { v("Palette") {
        path(fill = SolidColor(Color.White)) {
            moveTo(12f, 2f); curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f); curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
            curveTo(13.38f, 22f, 14.5f, 20.88f, 14.5f, 19.5f); curveTo(14.5f, 18.88f, 14.27f, 18.32f, 13.89f, 17.89f)
            curveTo(13.53f, 17.47f, 13.3f, 16.92f, 13.3f, 16.32f); curveTo(13.3f, 14.94f, 14.42f, 13.82f, 15.8f, 13.82f)
            horizontalLineTo(17.5f); curveTo(19.99f, 13.82f, 22f, 11.81f, 22f, 9.32f)
            curveTo(22f, 5.27f, 17.52f, 2f, 12f, 2f); close()
        }
    } }

    val Equalizer by lazy { v("Equalizer") {
        path(fill = SolidColor(Color.White)) {
            moveTo(4f, 10f); horizontalLineTo(7.5f); verticalLineTo(20f); horizontalLineTo(4f); close()
            moveTo(10.25f, 4f); horizontalLineTo(13.75f); verticalLineTo(20f); horizontalLineTo(10.25f); close()
            moveTo(16.5f, 13f); horizontalLineTo(20f); verticalLineTo(20f); horizontalLineTo(16.5f); close()
        }
    } }

    val Course by lazy { v("Course") {
        path(fill = SolidColor(Color.White)) {
            moveTo(12f, 3f); lineTo(1f, 9f); lineTo(12f, 15f); lineTo(21f, 10.09f); verticalLineTo(17f); horizontalLineTo(23f); verticalLineTo(9f); close()
            moveTo(5f, 13.18f); verticalLineTo(17.18f); lineTo(12f, 21f); lineTo(19f, 17.18f); verticalLineTo(13.18f); lineTo(12f, 17f); close()
        }
    } }

    val StopAfter by lazy { v("StopAfter") {
        path(fill = SolidColor(Color.White)) {
            moveTo(6f, 6f); horizontalLineTo(18f); verticalLineTo(18f); horizontalLineTo(6f); close()
        }
    } }

    val Bell by lazy { v("Bell") {
        path(fill = SolidColor(Color.White)) {
            moveTo(12f, 22f); curveTo(13.1f, 22f, 14f, 21.1f, 14f, 20f); horizontalLineTo(10f)
            curveTo(10f, 21.1f, 10.9f, 22f, 12f, 22f); close()
            moveTo(18f, 16f); verticalLineTo(11f)
            curveTo(18f, 7.93f, 16.36f, 5.36f, 13.5f, 4.68f); verticalLineTo(4f)
            curveTo(13.5f, 3.17f, 12.83f, 2.5f, 12f, 2.5f)
            curveTo(11.17f, 2.5f, 10.5f, 3.17f, 10.5f, 4f); verticalLineTo(4.68f)
            curveTo(7.63f, 5.36f, 6f, 7.92f, 6f, 11f); verticalLineTo(16f)
            lineTo(4f, 18f); verticalLineTo(19f); horizontalLineTo(20f); verticalLineTo(18f); close()
        }
    } }

    val Queue by lazy { v("Queue") {
        path(fill = SolidColor(Color.White)) {
            moveTo(3f, 6f); horizontalLineTo(15f); verticalLineTo(8.2f); horizontalLineTo(3f); close()
            moveTo(3f, 11f); horizontalLineTo(15f); verticalLineTo(13.2f); horizontalLineTo(3f); close()
            moveTo(3f, 16f); horizontalLineTo(11f); verticalLineTo(18.2f); horizontalLineTo(3f); close()
            moveTo(16f, 13f); verticalLineTo(20f); lineTo(22f, 16.5f); close()
        }
    } }

    val ImageArt by lazy { v("ImageArt") {
        path(fill = SolidColor(Color.White)) {
            moveTo(21f, 19f); verticalLineTo(5f); curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f)
            horizontalLineTo(5f); curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f); verticalLineTo(19f)
            curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f); horizontalLineTo(19f)
            curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f); close()
            moveTo(8.5f, 13.5f); lineTo(11f, 16.51f); lineTo(14.5f, 12f); lineTo(19f, 18f); horizontalLineTo(5f); close()
        }
    } }

    val Close by lazy { v("Close") {
        path(fill = SolidColor(Color.White)) {
            moveTo(19f, 6.41f); lineTo(17.59f, 5f); lineTo(12f, 10.59f); lineTo(6.41f, 5f)
            lineTo(5f, 6.41f); lineTo(10.59f, 12f); lineTo(5f, 17.59f); lineTo(6.41f, 19f)
            lineTo(12f, 13.41f); lineTo(17.59f, 19f); lineTo(19f, 17.59f); lineTo(13.41f, 12f); close()
        }
    } }


    val AspectRatio by lazy { v("AspectRatio") {
        path(fill = SolidColor(Color.White)) {
            moveTo(19f, 12f); horizontalLineTo(17f); verticalLineTo(15f); horizontalLineTo(14f); verticalLineTo(17f); horizontalLineTo(19f); close()
            moveTo(7f, 9f); horizontalLineTo(10f); verticalLineTo(7f); horizontalLineTo(5f); verticalLineTo(12f); horizontalLineTo(7f); close()
            moveTo(21f, 3f); horizontalLineTo(3f); curveTo(1.9f, 3f, 1f, 3.9f, 1f, 5f); verticalLineTo(19f)
            curveTo(1f, 20.1f, 1.9f, 21f, 3f, 21f); horizontalLineTo(21f); curveTo(22.1f, 21f, 23f, 20.1f, 23f, 19f)
            verticalLineTo(5f); curveTo(23f, 3.9f, 22.1f, 3f, 21f, 3f); close()
            moveTo(21f, 19f); horizontalLineTo(3f); verticalLineTo(5f); horizontalLineTo(21f); close()
        }
    } }

    val Bookmark by lazy { v("Bookmark") {
        path(fill = SolidColor(Color.White)) {
            moveTo(17f, 3f); horizontalLineTo(7f); curveTo(5.9f, 3f, 5f, 3.9f, 5f, 5f); verticalLineTo(21f)
            lineTo(12f, 18f); lineTo(19f, 21f); verticalLineTo(5f); curveTo(19f, 3.9f, 18.1f, 3f, 17f, 3f); close()
        }
    } }

    val Lyrics by lazy { v("Lyrics") {
        path(fill = SolidColor(Color.White)) {
            moveTo(3f, 5f); horizontalLineTo(15f); verticalLineTo(7.2f); horizontalLineTo(3f); close()
            moveTo(3f, 9.5f); horizontalLineTo(15f); verticalLineTo(11.7f); horizontalLineTo(3f); close()
            moveTo(3f, 14f); horizontalLineTo(11f); verticalLineTo(16.2f); horizontalLineTo(3f); close()
            moveTo(18f, 9f); verticalLineTo(16.5f); curveTo(17.5f, 16.2f, 16.9f, 16f, 16.2f, 16f)
            curveTo(14.7f, 16f, 13.5f, 17.1f, 13.5f, 18.5f); curveTo(13.5f, 19.9f, 14.7f, 21f, 16.2f, 21f)
            curveTo(17.8f, 21f, 19f, 19.9f, 19f, 18.5f); verticalLineTo(11.5f); horizontalLineTo(22f); verticalLineTo(9f); close()
        }
    } }

    val Pin by lazy { v("Pin") {
        path(fill = SolidColor(Color.White)) {
            moveTo(16f, 3f); horizontalLineTo(8f); verticalLineTo(5f); horizontalLineTo(9.5f); verticalLineTo(11f)
            lineTo(7f, 13.5f); verticalLineTo(15.5f); horizontalLineTo(11f); verticalLineTo(21f); lineTo(12f, 22f)
            lineTo(13f, 21f); verticalLineTo(15.5f); horizontalLineTo(17f); verticalLineTo(13.5f)
            lineTo(14.5f, 11f); verticalLineTo(5f); horizontalLineTo(16f); close()
        }
    } }

    val DragHandle by lazy { v("DragHandle") {
        path(fill = SolidColor(Color.White)) {
            moveTo(4f, 8.5f); horizontalLineTo(20f); verticalLineTo(10.5f); horizontalLineTo(4f); close()
            moveTo(4f, 13.5f); horizontalLineTo(20f); verticalLineTo(15.5f); horizontalLineTo(4f); close()
        }
    } }

    val AudioBoost by lazy { v("AudioBoost") {
        path(fill = SolidColor(Color.White)) {
            moveTo(3f, 9f); verticalLineTo(15f); horizontalLineTo(7f); lineTo(12f, 20f); verticalLineTo(4f); lineTo(7f, 9f); close()
            moveTo(15f, 8f); horizontalLineTo(17f); verticalLineTo(16f); horizontalLineTo(15f); close()
            moveTo(19f, 5f); horizontalLineTo(21f); verticalLineTo(19f); horizontalLineTo(19f); close()
        }
    } }

    val Wave by lazy { v("Wave") {
        path(fill = SolidColor(Color.White)) {
            moveTo(3f, 10f); horizontalLineTo(5.2f); verticalLineTo(14f); horizontalLineTo(3f); close()
            moveTo(7f, 6f); horizontalLineTo(9.2f); verticalLineTo(18f); horizontalLineTo(7f); close()
            moveTo(11f, 3f); horizontalLineTo(13.2f); verticalLineTo(21f); horizontalLineTo(11f); close()
            moveTo(15f, 7f); horizontalLineTo(17.2f); verticalLineTo(17f); horizontalLineTo(15f); close()
            moveTo(19f, 10f); horizontalLineTo(21.2f); verticalLineTo(14f); horizontalLineTo(19f); close()
        }
    } }

    val Info by lazy { v("Info") {
        path(fill = SolidColor(Color.White)) {
            moveTo(12f, 2f); curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f); curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f); curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f); close()
            moveTo(11f, 7f); horizontalLineTo(13f); verticalLineTo(9f); horizontalLineTo(11f); close()
            moveTo(11f, 11f); horizontalLineTo(13f); verticalLineTo(17f); horizontalLineTo(11f); close()
        }
    } }
}
