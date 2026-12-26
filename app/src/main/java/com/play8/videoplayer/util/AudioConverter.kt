package com.play8.videoplayer.util

import android.content.ContentValues
import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.naman14.androidlame.AndroidLame
import com.naman14.androidlame.LameBuilder
import com.play8.videoplayer.data.model.AudioConvertFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

object AudioConverter {

    suspend fun extractAudio(
        context: Context,
        sourceUri: Uri,
        outputBaseName: String,
        format: AudioConvertFormat,
        onProgress: (Float) -> Unit = {}
    ): Result<Pair<String, Long>> = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = outputBaseName.substringBeforeLast('.')
                .replace(Regex("[^a-zA-Z0-9_ -]"), "_")
                .trim()
                .ifBlank { "Play8_Audio" }
            val fileName = "${safeName}_${System.currentTimeMillis() % 10000}.${format.ext}"
            val tempFile = File(context.cacheDir, fileName)

            val durationMs = when (format) {
                AudioConvertFormat.M4A -> extractToM4a(context, sourceUri, tempFile, onProgress)
                AudioConvertFormat.MP3 -> extractToMp3(context, sourceUri, tempFile, onProgress)
            }

            val savedPath = saveToPublicMusic(context, tempFile, fileName, format)
            runCatching { tempFile.delete() }
            onProgress(1f)
            savedPath to durationMs
        }
    }

    private fun extractToM4a(
        context: Context,
        sourceUri: Uri,
        outFile: File,
        onProgress: (Float) -> Unit
    ): Long {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(context, sourceUri, null)
            var audioTrackIndex = -1
            var audioFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    audioFormat = fmt
                    break
                }
            }
            require(audioTrackIndex >= 0 && audioFormat != null) { "No audio track found in this video." }
            val durationUs = if (audioFormat.containsKey(MediaFormat.KEY_DURATION)) audioFormat.getLong(MediaFormat.KEY_DURATION) else 1L

            extractor.selectTrack(audioTrackIndex)
            val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val muxerTrack = muxer.addTrack(audioFormat)
            muxer.start()

            val buffer = ByteBuffer.allocate(512 * 1024)
            val info = MediaCodec.BufferInfo()
            while (true) {
                val sampleSize = extractor.readSampleData(buffer, 0)
                if (sampleSize < 0) break
                info.offset = 0
                info.size = sampleSize
                info.presentationTimeUs = extractor.sampleTime.coerceAtLeast(0L)
                info.flags = if ((extractor.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0)
                    MediaCodec.BUFFER_FLAG_KEY_FRAME else 0
                muxer.writeSampleData(muxerTrack, buffer, info)
                if (durationUs > 0L) onProgress((info.presentationTimeUs.toFloat() / durationUs.toFloat()).coerceIn(0f, 0.95f))
                extractor.advance()
            }
            muxer.stop()
            muxer.release()
            return durationUs / 1000L
        } finally {
            extractor.release()
        }
    }

    private fun extractToMp3(
        context: Context,
        sourceUri: Uri,
        outFile: File,
        onProgress: (Float) -> Unit
    ): Long {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        val fos = FileOutputStream(outFile)
        try {
            extractor.setDataSource(context, sourceUri, null)
            var audioTrackIndex = -1
            var audioFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    audioFormat = fmt
                    break
                }
            }
            require(audioTrackIndex >= 0 && audioFormat != null) { "No audio track found in this video." }
            val mime = audioFormat.getString(MediaFormat.KEY_MIME) ?: ""
            val durationUs = if (audioFormat.containsKey(MediaFormat.KEY_DURATION)) audioFormat.getLong(MediaFormat.KEY_DURATION) else 1L
            var sampleRate = if (audioFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)) audioFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE) else 44100
            var channels = if (audioFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) audioFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT) else 2

            extractor.selectTrack(audioTrackIndex)
            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(audioFormat, null, null, 0)
            codec.start()

            var lame: AndroidLame? = null
            val info = MediaCodec.BufferInfo()
            var sawInputEOS = false
            var sawOutputEOS = false
            val mp3Buf = ByteArray(16384 + 7200)

            while (!sawOutputEOS) {
                if (!sawInputEOS) {
                    val inIdx = codec.dequeueInputBuffer(10_000)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx) ?: continue
                        val sampleSize = extractor.readSampleData(inBuf, 0)
                        if (sampleSize < 0) {
                            codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            sawInputEOS = true
                        } else {
                            val pts = extractor.sampleTime.coerceAtLeast(0L)
                            codec.queueInputBuffer(inIdx, 0, sampleSize, pts, 0)
                            extractor.advance()
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 10_000)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFmt = codec.outputFormat
                        sampleRate = if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE) else sampleRate
                        channels = if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT) else channels
                    }
                    outIdx >= 0 -> {
                        if (lame == null) {
                            lame = LameBuilder()
                                .setInSampleRate(sampleRate)
                                .setOutSampleRate(sampleRate)
                                .setOutChannels(channels.coerceIn(1, 2))
                                .setOutBitrate(192)
                                .setQuality(5)
                                .build()
                        }
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null && info.size > 0) {
                            outBuf.position(info.offset)
                            outBuf.limit(info.offset + info.size)
                            val shorts = ShortArray(info.size / 2)
                            outBuf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(shorts)
                            val encoded = if (channels >= 2) {
                                val frames = shorts.size / 2
                                val left = ShortArray(frames)
                                val right = ShortArray(frames)
                                for (i in 0 until frames) {
                                    left[i] = shorts[i * 2]
                                    right[i] = shorts[i * 2 + 1]
                                }
                                lame.encode(left, right, frames, mp3Buf)
                            } else {
                                lame.encode(shorts, shorts, shorts.size, mp3Buf)
                            }
                            if (encoded > 0) fos.write(mp3Buf, 0, encoded)
                            if (durationUs > 0L) onProgress((info.presentationTimeUs.toFloat() / durationUs.toFloat()).coerceIn(0f, 0.95f))
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) sawOutputEOS = true
                    }
                }
            }
            val flushed = lame?.flush(mp3Buf) ?: 0
            if (flushed > 0) fos.write(mp3Buf, 0, flushed)
            lame?.close()
            return durationUs / 1000L
        } finally {
            runCatching { fos.close() }
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
            extractor.release()
        }
    }

    private fun saveToPublicMusic(
        context: Context,
        tempFile: File,
        fileName: String,
        format: AudioConvertFormat
    ): String {
        val mime = if (format == AudioConvertFormat.MP3) "audio/mpeg" else "audio/mp4"
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Audio.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Audio.Media.MIME_TYPE, mime)
                put(MediaStore.Audio.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MUSIC}/Play8")
                put(MediaStore.Audio.Media.IS_MUSIC, 1)
                put(MediaStore.Audio.Media.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    tempFile.inputStream().use { inp -> inp.copyTo(out) }
                }
                values.clear()
                values.put(MediaStore.Audio.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
                "Music/Play8/$fileName"
            } else {
                val fallback = File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), fileName)
                tempFile.copyTo(fallback, overwrite = true)
                fallback.absolutePath
            }
        } else {
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), "Play8")
                .apply { if (!exists()) mkdirs() }
            val dest = File(dir, fileName)
            tempFile.copyTo(dest, overwrite = true)
            dest.absolutePath
        }
    }
}
