package com.play8.videoplayer.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object Play8Icons {
    private fun vec(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }

    val Pause: ImageVector by lazy {
        vec("Pause") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 5f); horizontalLineTo(10f); verticalLineTo(19f); horizontalLineTo(6f); close()
                moveTo(14f, 5f); horizontalLineTo(18f); verticalLineTo(19f); horizontalLineTo(14f); close()
            }
        }
    }

    val SkipNext: ImageVector by lazy {
        vec("SkipNext") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 18f); lineTo(14.5f, 12f); lineTo(6f, 6f); close()
                moveTo(16f, 6f); horizontalLineTo(18.5f); verticalLineTo(18f); horizontalLineTo(16f); close()
            }
        }
    }

    val SkipPrev: ImageVector by lazy {
        vec("SkipPrev") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 6f); horizontalLineTo(8.5f); verticalLineTo(18f); horizontalLineTo(6f); close()
                moveTo(18f, 6f); lineTo(9.5f, 12f); lineTo(18f, 18f); close()
            }
        }
    }

    val FastForward: ImageVector by lazy {
        vec("FastForward") {
            path(fill = SolidColor(Color.White)) {
                moveTo(4f, 18f); lineTo(12.5f, 12f); lineTo(4f, 6f); close()
                moveTo(13f, 6f); verticalLineTo(18f); lineTo(21.5f, 12f); close()
            }
        }
    }

    val FastRewind: ImageVector by lazy {
        vec("FastRewind") {
            path(fill = SolidColor(Color.White)) {
                moveTo(11f, 18f); verticalLineTo(6f); lineTo(2.5f, 12f); close()
                moveTo(11.5f, 12f); lineTo(20f, 18f); verticalLineTo(6f); close()
            }
        }
    }

    val Folder: ImageVector by lazy {
        vec("Folder") {
            path(fill = SolidColor(Color.White)) {
                moveTo(10f, 4f); horizontalLineTo(4f)
                curveTo(2.9f, 4f, 2f, 4.9f, 2f, 6f)
                verticalLineTo(18f)
                curveTo(2f, 19.1f, 2.9f, 20f, 4f, 20f)
                horizontalLineTo(20f)
                curveTo(21.1f, 20f, 22f, 19.1f, 22f, 18f)
                verticalLineTo(8f)
                curveTo(22f, 6.9f, 21.1f, 6f, 20f, 6f)
                horizontalLineTo(12f); close()
            }
        }
    }

    val VideoLib: ImageVector by lazy {
        vec("VideoLib") {
            path(fill = SolidColor(Color.White)) {
                moveTo(4f, 6f); horizontalLineTo(2f); verticalLineTo(20f)
                curveTo(2f, 21.1f, 2.9f, 22f, 4f, 22f); horizontalLineTo(18f)
                verticalLineTo(20f); horizontalLineTo(4f); close()
                moveTo(20f, 2f); horizontalLineTo(8f)
                curveTo(6.9f, 2f, 6f, 2.9f, 6f, 4f); verticalLineTo(16f)
                curveTo(6f, 17.1f, 6.9f, 18f, 8f, 18f); horizontalLineTo(20f)
                curveTo(21.1f, 18f, 22f, 17.1f, 22f, 16f); verticalLineTo(4f)
                curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f); close()
                moveTo(12f, 14.5f); verticalLineTo(5.5f); lineTo(18f, 10f); close()
            }
        }
    }

    val Playlist: ImageVector by lazy {
        vec("Playlist") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 6f); horizontalLineTo(15f); verticalLineTo(8.2f); horizontalLineTo(3f); close()
                moveTo(3f, 10.5f); horizontalLineTo(15f); verticalLineTo(12.7f); horizontalLineTo(3f); close()
                moveTo(3f, 15f); horizontalLineTo(11f); verticalLineTo(17.2f); horizontalLineTo(3f); close()
                moveTo(15f, 14f); verticalLineTo(20f); lineTo(21f, 17f); close()
            }
        }
    }

    val Headphones: ImageVector by lazy {
        vec("Headphones") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 3f)
                curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
                verticalLineTo(19f)
                curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f)
                horizontalLineTo(8f); verticalLineTo(13f); horizontalLineTo(5f); verticalLineTo(12f)
                curveTo(5f, 8.13f, 8.13f, 5f, 12f, 5f)
                curveTo(15.87f, 5f, 19f, 8.13f, 19f, 12f)
                verticalLineTo(13f); horizontalLineTo(16f); verticalLineTo(21f); horizontalLineTo(19f)
                curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f)
                verticalLineTo(12f)
                curveTo(21f, 7.03f, 16.97f, 3f, 12f, 3f); close()
            }
        }
    }

    val Shuffle: ImageVector by lazy {
        vec("Shuffle") {
            path(fill = SolidColor(Color.White)) {
                moveTo(10.59f, 9.17f); lineTo(5.41f, 4f); lineTo(4f, 5.41f); lineTo(9.17f, 10.58f); close()
                moveTo(14.5f, 4f); lineTo(16.54f, 6.04f); lineTo(4f, 18.59f); lineTo(5.41f, 20f)
                lineTo(17.96f, 7.46f); lineTo(20f, 9.5f); verticalLineTo(4f); close()
                moveTo(14.83f, 13.41f); lineTo(13.42f, 14.82f); lineTo(16.55f, 17.95f)
                lineTo(14.5f, 20f); horizontalLineTo(20f); verticalLineTo(14.5f); lineTo(17.96f, 16.54f); close()
            }
        }
    }

    val Repeat: ImageVector by lazy {
        vec("Repeat") {
            path(fill = SolidColor(Color.White)) {
                moveTo(7f, 7f); horizontalLineTo(17f); verticalLineTo(10f); lineTo(21f, 6f)
                lineTo(17f, 2f); verticalLineTo(5f); horizontalLineTo(5f); verticalLineTo(11f); horizontalLineTo(7f); close()
                moveTo(17f, 17f); horizontalLineTo(7f); verticalLineTo(14f); lineTo(3f, 18f)
                lineTo(7f, 22f); verticalLineTo(19f); horizontalLineTo(19f); verticalLineTo(13f); horizontalLineTo(17f); close()
            }
        }
    }

    val Volume: ImageVector by lazy {
        vec("Volume") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 9f); verticalLineTo(15f); horizontalLineTo(7f); lineTo(12f, 20f); verticalLineTo(4f)
                lineTo(7f, 9f); close()
                moveTo(16.5f, 12f)
                curveTo(16.5f, 10.23f, 15.48f, 8.71f, 14f, 7.97f)
                verticalLineTo(16.02f)
                curveTo(15.48f, 15.29f, 16.5f, 13.77f, 16.5f, 12f); close()
            }
        }
    }

    val Brightness: ImageVector by lazy {
        vec("Brightness") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 7f); curveTo(9.24f, 7f, 7f, 9.24f, 7f, 12f)
                curveTo(7f, 14.76f, 9.24f, 17f, 12f, 17f)
                curveTo(14.76f, 17f, 17f, 14.76f, 17f, 12f)
                curveTo(17f, 9.24f, 14.76f, 7f, 12f, 7f); close()
                moveTo(11f, 2f); horizontalLineTo(13f); verticalLineTo(5f); horizontalLineTo(11f); close()
                moveTo(11f, 19f); horizontalLineTo(13f); verticalLineTo(22f); horizontalLineTo(11f); close()
                moveTo(2f, 11f); horizontalLineTo(5f); verticalLineTo(13f); horizontalLineTo(2f); close()
                moveTo(19f, 11f); horizontalLineTo(22f); verticalLineTo(13f); horizontalLineTo(19f); close()
            }
        }
    }

    val Subtitles: ImageVector by lazy {
        vec("Subtitles") {
            path(fill = SolidColor(Color.White)) {
                moveTo(20f, 4f); horizontalLineTo(4f)
                curveTo(2.9f, 4f, 2f, 4.9f, 2f, 6f); verticalLineTo(18f)
                curveTo(2f, 19.1f, 2.9f, 20f, 4f, 20f); horizontalLineTo(20f)
                curveTo(21.1f, 20f, 22f, 19.1f, 22f, 18f); verticalLineTo(6f)
                curveTo(22f, 4.9f, 21.1f, 4f, 20f, 4f); close()
                moveTo(4f, 12f); horizontalLineTo(8f); verticalLineTo(14f); horizontalLineTo(4f); close()
                moveTo(14f, 18f); horizontalLineTo(4f); verticalLineTo(16f); horizontalLineTo(14f); close()
                moveTo(20f, 18f); horizontalLineTo(16f); verticalLineTo(16f); horizontalLineTo(20f); close()
                moveTo(20f, 14f); horizontalLineTo(10f); verticalLineTo(12f); horizontalLineTo(20f); close()
            }
        }
    }

    val AudioTrack: ImageVector by lazy {
        vec("AudioTrack") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 3f); verticalLineTo(13.55f)
                curveTo(11.41f, 13.21f, 10.73f, 13f, 10f, 13f)
                curveTo(7.79f, 13f, 6f, 14.79f, 6f, 17f)
                curveTo(6f, 19.21f, 7.79f, 21f, 10f, 21f)
                curveTo(12.21f, 21f, 14f, 19.21f, 14f, 17f)
                verticalLineTo(7f); horizontalLineTo(18f); verticalLineTo(3f); close()
            }
        }
    }

    val Grid: ImageVector by lazy {
        vec("Grid") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 3f); horizontalLineTo(11f); verticalLineTo(11f); horizontalLineTo(3f); close()
                moveTo(13f, 3f); horizontalLineTo(21f); verticalLineTo(11f); horizontalLineTo(13f); close()
                moveTo(3f, 13f); horizontalLineTo(11f); verticalLineTo(21f); horizontalLineTo(3f); close()
                moveTo(13f, 13f); horizontalLineTo(21f); verticalLineTo(21f); horizontalLineTo(13f); close()
            }
        }
    }

    val ListRows: ImageVector by lazy {
        vec("ListRows") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 5f); horizontalLineTo(21f); verticalLineTo(8f); horizontalLineTo(3f); close()
                moveTo(3f, 10.5f); horizontalLineTo(21f); verticalLineTo(13.5f); horizontalLineTo(3f); close()
                moveTo(3f, 16f); horizontalLineTo(21f); verticalLineTo(19f); horizontalLineTo(3f); close()
            }
        }
    }

    val Link: ImageVector by lazy {
        vec("Link") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3.9f, 12f); curveTo(3.9f, 10.29f, 5.29f, 8.9f, 7f, 8.9f)
                horizontalLineTo(11f); verticalLineTo(7f); horizontalLineTo(7f)
                curveTo(4.24f, 7f, 2f, 9.24f, 2f, 12f)
                curveTo(2f, 14.76f, 4.24f, 17f, 7f, 17f)
                horizontalLineTo(11f); verticalLineTo(15.1f); horizontalLineTo(7f)
                curveTo(5.29f, 15.1f, 3.9f, 13.71f, 3.9f, 12f); close()
                moveTo(8f, 13f); horizontalLineTo(16f); verticalLineTo(11f); horizontalLineTo(8f); close()
                moveTo(17f, 7f); horizontalLineTo(13f); verticalLineTo(8.9f); horizontalLineTo(17f)
                curveTo(18.71f, 8.9f, 20.1f, 10.29f, 20.1f, 12f)
                curveTo(20.1f, 13.71f, 18.71f, 15.1f, 17f, 15.1f)
                horizontalLineTo(13f); verticalLineTo(17f); horizontalLineTo(17f)
                curveTo(19.76f, 17f, 22f, 14.76f, 22f, 12f)
                curveTo(22f, 9.24f, 19.76f, 7f, 17f, 7f); close()
            }
        }
    }

    val PiP: ImageVector by lazy {
        vec("PiP") {
            path(fill = SolidColor(Color.White)) {
                moveTo(19f, 11f); horizontalLineTo(11f); verticalLineTo(17f); horizontalLineTo(19f); close()
                moveTo(21f, 3f); horizontalLineTo(3f); curveTo(1.9f, 3f, 1f, 3.9f, 1f, 5f); verticalLineTo(19f)
                curveTo(1f, 20.1f, 1.9f, 21f, 3f, 21f); horizontalLineTo(21f)
                curveTo(22.1f, 21f, 23f, 20.1f, 23f, 19f); verticalLineTo(5f)
                curveTo(23f, 3.9f, 22.1f, 3f, 21f, 3f); close()
                moveTo(21f, 19f); horizontalLineTo(3f); verticalLineTo(5f); horizontalLineTo(21f); close()
            }
        }
    }

    val Rotate: ImageVector by lazy {
        vec("Rotate") {
            path(fill = SolidColor(Color.White)) {
                moveTo(16.48f, 2.52f); curveTo(19.7f, 4.07f, 22f, 7.24f, 22.45f, 11f)
                horizontalLineTo(23.95f)
                curveTo(23.44f, 4.84f, 18.29f, 0f, 12f, 0f)
                lineTo(11.34f, 0.03f); lineTo(15.15f, 3.84f); close()
                moveTo(7.52f, 21.48f); curveTo(4.3f, 19.93f, 2f, 16.76f, 1.55f, 13f)
                horizontalLineTo(0.05f)
                curveTo(0.56f, 19.16f, 5.71f, 24f, 12f, 24f)
                lineTo(12.66f, 23.97f); lineTo(8.85f, 20.16f); close()
                moveTo(10.23f, 6.23f); lineTo(17.77f, 13.77f); lineTo(13.77f, 17.77f); lineTo(6.23f, 10.23f); close()
            }
        }
    }
}
