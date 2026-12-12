package app.hopnhat.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import android.net.Uri
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WallpaperImporter(private val context: Context) {
    suspend fun import(uri: Uri): String = withContext(Dispatchers.IO) {
        require(uri.scheme == "content") { "Only system-selected images are supported" }
        val temporary = File.createTempFile("wallpaper-", ".input", context.cacheDir)
        try {
            context.contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "The selected image is no longer available" }
                temporary.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var size = 0L
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        size += count
                        require(size <= 20L * 1024 * 1024) { "Image exceeds 20 MB" }
                        output.write(buffer, 0, count)
                    }
                }
            }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(temporary.path, bounds)
            require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Unsupported image" }
            require(bounds.outWidth.toLong() * bounds.outHeight <= 80_000_000L) { "Image dimensions are too large" }
            val options = BitmapFactory.Options().apply {
                inSampleSize = 1
                while (bounds.outWidth / inSampleSize > 1600 || bounds.outHeight / inSampleSize > 1600) inSampleSize *= 2
            }
            val bitmap = requireNotNull(BitmapFactory.decodeFile(temporary.path, options)) { "Cannot decode image" }
            val orientation = runCatching {
                ExifInterface(temporary.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
            val matrix = orientationMatrix(orientation)
            val oriented = if (matrix.isIdentity) bitmap else Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            val directory = File(context.filesDir, "wallpapers").apply { mkdirs() }
            val destination = File(directory, "${UUID.randomUUID()}.jpg")
            try {
                destination.outputStream().use { check(oriented.compress(Bitmap.CompressFormat.JPEG, 88, it)) }
                destination.path
            } catch (exception: Exception) {
                destination.delete()
                throw exception
            } finally {
                if (oriented !== bitmap) oriented.recycle()
                bitmap.recycle()
            }
        } finally {
            temporary.delete()
        }
    }

    private fun orientationMatrix(orientation: Int) = Matrix().apply {
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { setRotate(90f); postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> { setRotate(270f); postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(270f)
        }
    }
}
