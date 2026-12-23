package org.opencarproject.launcher.data.source

import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * The driver's own startup video or picture: a private copy, so it still plays if the original
 * (often on a USB stick) is gone. Outside backups, whose quota a video would exhaust.
 */
object StartupMediaSource {

    class Media(val file: File, val isVideo: Boolean)

    fun current(context: Context): Media? =
        video(context).takeIf { it.exists() }?.let { Media(it, isVideo = true) }
            ?: image(context).takeIf { it.exists() }?.let { Media(it, isVideo = false) }

    /** Copies [uri] and replaces the previous one; false (keeping the previous) if it can't be shown. */
    suspend fun import(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        val temp = File(context.noBackupFilesDir, "startup_import")
        runCatching {
            context.contentResolver.openInputStream(uri)!!.use { input -> temp.outputStream().use { input.copyTo(it) } }
            val target = when {
                isImage(temp) -> image(context)
                isVideo(temp) -> video(context)
                else -> return@runCatching false
            }
            temp.renameTo(target).also { moved ->
                if (moved) (if (target == video(context)) image(context) else video(context)).delete()
            }
        }.getOrDefault(false).also { temp.delete() }
    }

    private fun video(context: Context) = File(context.noBackupFilesDir, "startup_video")
    private fun image(context: Context) = File(context.noBackupFilesDir, "startup_image")

    private fun isImage(file: File): Boolean {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        return bounds.outWidth > 0
    }

    private fun isVideo(file: File): Boolean {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.path)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO) != null
        } catch (_: RuntimeException) {
            false
        } finally {
            retriever.release()
        }
    }
}
