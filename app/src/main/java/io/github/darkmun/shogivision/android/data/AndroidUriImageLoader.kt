package io.github.darkmun.shogivision.android.data

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.core.net.toUri
import io.github.darkmun.shogivision.android.domain.ImageLoader
import io.github.darkmun.shogivision.android.domain.Result
import io.github.darkmun.shogivision.android.domain.failure.ImageLoadFailure
import io.github.darkmun.shogivision.android.domain.flatMap
import io.github.darkmun.shogivision.android.domain.model.ImageSource
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException
import javax.inject.Inject

class AndroidUriImageLoader @Inject constructor(
    private val contentResolver: ContentResolver,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
): ImageLoader {
    override suspend fun load(source: ImageSource): Result<RawRgbImage, ImageLoadFailure> = withContext(dispatcher) {
        val uri = source.value.toUri()

        getBitmap(uri).flatMap { bitmap ->
            val argbBitmap = if (bitmap.config != Bitmap.Config.ARGB_8888) {
                bitmap.copy(Bitmap.Config.ARGB_8888, false).also { bitmap.recycle() }
            } else {
                bitmap
            }

            val width = argbBitmap.width
            val height = argbBitmap.height
            val totalPixels = width * height

            val argbPixels = IntArray(totalPixels)
            argbBitmap.getPixels(argbPixels, 0, width, 0, 0, width, height)
            argbBitmap.recycle()

            // 4. Извлекаем каналы R, G, B (отбрасывая Alpha) в плоский ByteArray
            val rgbBytes = ByteArray(totalPixels * 3)
            var byteIndex = 0
            for (pixel in argbPixels) {
                rgbBytes[byteIndex++] = ((pixel shr 16) and 0xFF).toByte() // Red
                rgbBytes[byteIndex++] = ((pixel shr 8) and 0xFF).toByte()  // Green
                rgbBytes[byteIndex++] = (pixel and 0xFF).toByte()          // Blue
            }

            Result.Success(
                RawRgbImage(
                    pixels = rgbBytes,
                    width = width,
                    height = height
                )
            )
        }

    }

    private fun getBitmap(uri: Uri): Result<Bitmap, ImageLoadFailure> {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val source = ImageDecoder.createSource(contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } catch (_: FileNotFoundException) {
                return Result.Failure(ImageLoadFailure.SourceNotFound)
            } catch (e: ImageDecoder.DecodeException) {
                return Result.Failure(ImageLoadFailure.DecodeFailed(e.message))
            }
        } else {
            try {
                contentResolver.openInputStream(uri)?.use { inputStream ->
                    BitmapFactory.decodeStream(inputStream)
                        ?: return Result.Failure(ImageLoadFailure.DecodeFailed())
                } ?: return Result.Failure(ImageLoadFailure.SourceNotFound)
            } catch (_: FileNotFoundException) {
                return Result.Failure(ImageLoadFailure.SourceNotFound)
            }
        }
        return Result.Success(bitmap)
    }
}
