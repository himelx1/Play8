package com.play8.videoplayer.data.repository

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.play8.videoplayer.data.db.Play8Database
import com.play8.videoplayer.data.db.VaultItemEntity
import com.play8.videoplayer.data.model.VideoFolder
import com.play8.videoplayer.data.model.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class VideoRepository(
    private val context: Context,
    private val db: Play8Database
) {
    private val vaultDir: File
        get() = File(context.filesDir, "vault").apply { if (!exists()) mkdirs() }

    suspend fun scanDeviceVideos(): List<VideoItem> = withContext(Dispatchers.IO) {
        val result = mutableListOf<VideoItem>()
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME
        )

        val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"
        context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
            val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
            val wCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
            val hCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
            val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
            val bucketCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val name = cursor.getString(nameCol) ?: "Video $id"
                val path = cursor.getString(dataCol) ?: ""
                val duration = cursor.getLong(durCol)
                val size = cursor.getLong(sizeCol)
                val width = cursor.getInt(wCol)
                val height = cursor.getInt(hCol)
                val dateAdded = cursor.getLong(dateCol)
                val bucket = cursor.getString(bucketCol) ?: File(path).parentFile?.name ?: "Internal"
                val folderPath = File(path).parent ?: bucket
                val uri = ContentUris.withAppendedId(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    id
                )
                val sidecarSub = findSidecarSubtitle(path)

                result.add(
                    VideoItem(
                        id = id,
                        title = name,
                        uriString = uri.toString(),
                        path = path,
                        folderName = bucket,
                        folderPath = folderPath,
                        durationMs = duration,
                        sizeBytes = size,
                        width = width,
                        height = height,
                        dateAddedSec = dateAdded,
                        subtitleUriString = sidecarSub
                    )
                )
            }
        }
        result
    }

    fun groupByFolders(videos: List<VideoItem>): List<VideoFolder> {
        return videos.groupBy { it.folderPath }
            .map { (path, items) ->
                VideoFolder(
                    name = items.firstOrNull()?.folderName ?: "Folder",
                    path = path,
                    videos = items
                )
            }
            .sortedBy { it.name.lowercase() }
    }

    private fun findSidecarSubtitle(videoPath: String): String? {
        if (videoPath.isBlank()) return null
        val videoFile = File(videoPath)
        val parent = videoFile.parentFile ?: return null
        val baseName = videoFile.nameWithoutExtension
        val extensions = listOf("srt", "ass", "vtt")
        for (ext in extensions) {
            val candidate = File(parent, "$baseName.$ext")
            if (candidate.exists() && candidate.canRead()) {
                return Uri.fromFile(candidate).toString()
            }
        }
        return null
    }

    suspend fun importToVault(video: VideoItem): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val srcUri = Uri.parse(video.uriString)
            val ext = video.title.substringAfterLast('.', "mp4")
            val destFile = File(vaultDir, "${UUID.randomUUID()}.$ext")
            context.contentResolver.openInputStream(srcUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext false

            db.dao().insertVaultItem(
                VaultItemEntity(
                    title = video.title,
                    privateFilePath = destFile.absolutePath,
                    originalPath = video.path,
                    durationMs = video.durationMs,
                    sizeBytes = destFile.length(),
                    addedAt = System.currentTimeMillis()
                )
            )
            true
        }.getOrDefault(false)
    }

    suspend fun deleteFromVault(item: VaultItemEntity) = withContext(Dispatchers.IO) {
        runCatching { File(item.privateFilePath).delete() }
        db.dao().deleteVaultItem(item)
    }
}
