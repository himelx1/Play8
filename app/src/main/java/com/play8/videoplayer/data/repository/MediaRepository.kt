package com.play8.videoplayer.data.repository

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.play8.videoplayer.data.db.Play8Database
import com.play8.videoplayer.data.db.VaultItemEntity
import com.play8.videoplayer.data.model.VideoFolder
import com.play8.videoplayer.data.model.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class MediaRepository(
    private val context: Context,
    private val db: Play8Database
) {
    private val vaultDir: File
        get() = File(context.filesDir, "private_vault").apply {
            if (!exists()) mkdirs()
            val nomedia = File(this, ".nomedia")
            if (!nomedia.exists()) nomedia.createNewFile()
        }

    suspend fun scanVideos(): List<VideoItem> = withContext(Dispatchers.IO) {
        val list = mutableListOf<VideoItem>()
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
        context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection, null, null,
            "${MediaStore.Video.Media.DATE_ADDED} DESC"
        )?.use { c ->
            val idC = c.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameC = c.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val dataC = c.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
            val durC = c.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val sizeC = c.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
            val wC = c.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
            val hC = c.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
            val dateC = c.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
            val buckC = c.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
            while (c.moveToNext()) {
                val id = c.getLong(idC)
                val path = c.getString(dataC) ?: ""
                val bucket = c.getString(buckC) ?: File(path).parentFile?.name ?: "Internal"
                val folderPath = File(path).parent ?: bucket
                list.add(
                    VideoItem(
                        id = id,
                        title = c.getString(nameC) ?: "Video $id",
                        uriString = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id).toString(),
                        path = path,
                        folderName = bucket,
                        folderPath = folderPath,
                        durationMs = c.getLong(durC),
                        sizeBytes = c.getLong(sizeC),
                        width = c.getInt(wC),
                        height = c.getInt(hC),
                        dateAddedSec = c.getLong(dateC),
                        subtitleUriString = findSidecarSubtitle(path)
                    )
                )
            }
        }
        list
    }

    suspend fun scanAudio(): List<VideoItem> = withContext(Dispatchers.IO) {
        val list = mutableListOf<VideoItem>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.ARTIST
        )
        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            "${MediaStore.Audio.Media.IS_MUSIC} != 0 OR ${MediaStore.Audio.Media.DURATION} > 5000",
            null,
            "${MediaStore.Audio.Media.DATE_ADDED} DESC"
        )?.use { c ->
            val idC = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val nameC = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val dataC = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val durC = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val sizeC = c.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val dateC = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val artC = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            while (c.moveToNext()) {
                val id = c.getLong(idC)
                val path = c.getString(dataC) ?: ""
                val artist = c.getString(artC)?.takeIf { it != "<unknown>" } ?: "Local Audio"
                list.add(
                    VideoItem(
                        id = -id - 1000L,
                        title = c.getString(nameC) ?: "Audio $id",
                        uriString = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id).toString(),
                        path = path,
                        folderName = artist,
                        folderPath = File(path).parent ?: "audio",
                        durationMs = c.getLong(durC),
                        sizeBytes = c.getLong(sizeC),
                        width = 0, height = 0,
                        dateAddedSec = c.getLong(dateC),
                        isAudio = true
                    )
                )
            }
        }
        list
    }

    fun groupByFolders(videos: List<VideoItem>): List<VideoFolder> =
        videos.groupBy { it.folderPath }
            .map { (path, items) -> VideoFolder(items.first().folderName, path, items) }
            .sortedBy { it.name.lowercase() }

    private fun findSidecarSubtitle(videoPath: String): String? {
        if (videoPath.isBlank()) return null
        val file = File(videoPath)
        val parent = file.parentFile ?: return null
        val base = file.nameWithoutExtension
        for (ext in listOf("srt", "ass", "vtt")) {
            val cand = File(parent, "$base.$ext")
            if (cand.exists() && cand.canRead()) return Uri.fromFile(cand).toString()
        }
        return null
    }

    // Copies into private vault (.nomedia) and attempts removal of original.
    // Returns Uri that still needs user delete-confirmation dialog on Android 11+, or null if already moved!
    suspend fun moveVideoToVault(video: VideoItem): Pair<Boolean, Uri?> = withContext(Dispatchers.IO) {
        runCatching {
            val srcUri = Uri.parse(video.uriString)
            val ext = video.title.substringAfterLast('.', "mp4")
            val dest = File(vaultDir, "${UUID.randomUUID()}.$ext")
            context.contentResolver.openInputStream(srcUri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext false to null

            db.dao().insertVaultItem(
                VaultItemEntity(
                    title = video.title,
                    privateFilePath = dest.absolutePath,
                    originalPath = video.path,
                    durationMs = video.durationMs,
                    sizeBytes = dest.length(),
                    addedAt = System.currentTimeMillis()
                )
            )

            // Try direct delete (works on Android 8–10 and app-owned files);
            // on Android 11+ MediaStore returns RecoverableSecurityException / needs createDeleteRequest!
            val deleted = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                val rows = context.contentResolver.delete(srcUri, null, null)
                rows > 0 || runCatching { File(video.path).delete() }.getOrDefault(false)
            } else {
                false
            }
            true to (if (deleted) null else srcUri)
        }.getOrDefault(false to null)
    }

    suspend fun deleteFromVault(item: VaultItemEntity) = withContext(Dispatchers.IO) {
        runCatching { File(item.privateFilePath).delete() }
        db.dao().deleteVaultItem(item)
    }
}
