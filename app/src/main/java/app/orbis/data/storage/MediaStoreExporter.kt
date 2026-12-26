package app.orbis.data.storage

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import app.orbis.domain.model.MediaType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Exports generated images, videos, and audio to Pictures/Orbis, Movies/Orbis,
 * or Music/Orbis via Android MediaStore so files survive app deletion.
 */
@Singleton
class MediaStoreExporter @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun saveToGallery(
        bytes: ByteArray,
        type: MediaType,
        mimeType: String,
        extension: String,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = "Orbis_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.$extension"
            val (collection, relativeDir) = when (type) {
                MediaType.IMAGE -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI to "${Environment.DIRECTORY_PICTURES}/Orbis"
                MediaType.VIDEO -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI to "${Environment.DIRECTORY_MOVIES}/Orbis"
                MediaType.AUDIO -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI to "${Environment.DIRECTORY_MUSIC}/Orbis"
            }
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }
            val uri = context.contentResolver.insert(collection, values)
                ?: error("Could not create MediaStore entry (storage may be full).")
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
            } ?: error("Failed to open output stream for MediaStore.")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
            }
            uri
        }
    }

    suspend fun savePrivateFile(bytes: ByteArray, extension: String): File = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "media_cache").apply { mkdirs() }
        val file = File(dir, "${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.$extension")
        file.writeBytes(bytes)
        file
    }

    fun clearPrivateCache() {
        File(context.filesDir, "media_cache").deleteRecursively()
    }
}
