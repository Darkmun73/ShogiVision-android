package io.github.darkmun.shogivision.android.data

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.darkmun.shogivision.android.domain.Result
import io.github.darkmun.shogivision.android.domain.failure.ImageLoadFailure
import io.github.darkmun.shogivision.android.domain.model.ImageSource
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class AndroidUriImageLoaderTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun load_validImage_returnsRgbPixelsInRowMajorOrder() = runTest {
        val imageFile = createPng(
            width = 2,
            height = 1,
            colors = intArrayOf(
                0xFFFF0000.toInt(), // red
                0x8000FF00.toInt()  // half-transparent green
            )
        )
        val loader = AndroidUriImageLoader(context.contentResolver, StandardTestDispatcher(testScheduler))
        val source = ImageSource(imageFile.toURI().toString())
        val expected = RawRgbImage(
            width = 2,
            height = 1,
            pixels = byteArrayOf(0xFF.toByte(), 0, 0, 0, 0xFF.toByte(), 0)
        )

        val result = loader.load(source)

        Assert.assertTrue("Expected success, got $result", result is Result.Success)
        val image = (result as Result.Success).data
        Assert.assertEquals(expected, image)
    }

    @Test
    fun load_missingUri_returnsSourceNotFound() = runTest {
        val missingFile = File(context.cacheDir, "does-not-exist-${System.nanoTime()}.png")
        val loader = AndroidUriImageLoader(context.contentResolver, StandardTestDispatcher(testScheduler))
        val source = ImageSource(missingFile.toURI().toString())

        val result = loader.load(source)

        Assert.assertEquals(Result.Failure(ImageLoadFailure.SourceNotFound), result)
    }

    @Test
    fun load_invalidImage_returnsDecodeFailed() = runTest {
        val invalidFile = File(context.cacheDir, "invalid-${System.nanoTime()}.png")
        invalidFile.writeBytes(byteArrayOf(1, 2, 3, 4, 5))
        val loader = AndroidUriImageLoader(context.contentResolver, StandardTestDispatcher(testScheduler))
        val source = ImageSource(invalidFile.toURI().toString())

        val result = loader.load(source)

        Assert.assertTrue(result is Result.Failure && result.failure is ImageLoadFailure.DecodeFailed)
    }

    private fun createPng(width: Int, height: Int, colors: IntArray): File {
        val bitmap = Bitmap.createBitmap(colors, width, height, Bitmap.Config.ARGB_8888)
        val file = File(context.cacheDir, "image-${System.nanoTime()}.png")
        file.outputStream().use { output ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
        }
        bitmap.recycle()
        return file
    }
}





