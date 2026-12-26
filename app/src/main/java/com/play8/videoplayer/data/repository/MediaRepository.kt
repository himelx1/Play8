package com.play8.videoplayer.data.repository

import android.content.ContentUris
import android.content.Context
import android.media.MediaScannerConnection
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
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID
        )
        val albumArtBase = Uri.parse("content://media/external/audio/albumart")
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
            val albC = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albIdC = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            while (c.moveToNext()) {
                val id = c.getLong(idC)
                val path = c.getString(dataC) ?: ""
                val artist = c.getString(artC)?.takeIf { it != "<unknown>" } ?: "Unknown Artist"
                val album = c.getString(albC)?.takeIf { it != "<unknown>" } ?: File(path).parentFile?.name ?: "Music"
                val albumId = c.getLong(albIdC)
                val artUri = if (albumId > 0L) ContentUris.withAppendedId(albumArtBase, albumId).toString() else null
                list.add(
                    VideoItem(
                        id = -id - 1000L,
                        title = c.getString(nameC) ?: "Audio $id",
                        uriString = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id).toString(),
                        path = path,
                        folderName = File(path).parentFile?.name ?: "Music",
                        folderPath = File(path).parent ?: "audio",
                        durationMs = c.getLong(durC),
                        sizeBytes = c.getLong(sizeC),
                        width = 0, height = 0,
                        dateAddedSec = c.getLong(dateC),
                        isAudio = true,
                        albumName = album,
                        artistName = artist,
                        albumArtUri = artUri
                    )
                )
            }
        }
        list
    }

    fun groupByFolders(videos: List<VideoItem>, pinnedPaths: Set<String> = emptySet()): List<VideoFolder> =
        videos.groupBy { it.folderPath }
            .map { (path, items) ->
                VideoFolder(
                    name = items.first().folderName,
                    path = path,
                    videos = items,
                    isPinned = path in pinnedPaths
                )
            }
            .sortedWith(compareByDescending<VideoFolder> { it.isPinned }.thenBy { it.name.lowercase() })

    suspend fun renameFolderOnDevice(folderPath: String, newName: String): Boolean = withContext(Dispatchers.IO) {
        val clean = newName.trim().replace("/", "_").replace("\\", "_")
        if (clean.isEmpty()) return@withContext false
        val src = File(folderPath)
        val parent = src.parentFile ?: return@withContext false
        val dst = File(parent, clean)
        if (!src.exists() || dst.exists()) return@withContext false
        val ok = runCatching { src.renameTo(dst) }.getOrDefault(false)
        if (ok) {
            val filesToScan = dst.listFiles()?.map { it.absolutePath }?.toTypedArray() ?: emptyArray()
            if (filesToScan.isNotEmpty()) {
                MediaScannerConnection.scanFile(context, filesToScan, null, null)
            }
        }
        ok
    }

    fun findSidecarLyrics(audioPath: String): File? {
        if (audioPath.isBlank()) return null
        val file = File(audioPath)
        val parent = file.parentFile ?: return null
        val cand = File(parent, "${file.nameWithoutExtension}.lrc")
        return if (cand.exists() && cand.canRead()) cand else null
    }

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
