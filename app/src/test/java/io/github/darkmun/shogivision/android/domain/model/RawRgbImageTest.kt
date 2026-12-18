package io.github.darkmun.shogivision.android.domain.model

import org.junit.Test
import org.junit.Assert

class RawRgbImageTest {

    @Test
    fun createImage_negativeWidth_throwsIllegalArgumentException() {
        val width = -5

        Assert.assertThrows(IllegalArgumentException::class.java) {
            RawRgbImage(ByteArray(2), width, 5)
        }
    }

    @Test
    fun createImage_zeroWidth_throwsIllegalArgumentException() {
        val width = 0

        Assert.assertThrows(IllegalArgumentException::class.java) {
            RawRgbImage(ByteArray(0), width, 5)
        }
    }

    @Test
    fun createImage_negativeHeight_throwsIllegalArgumentException() {
        val height = -1

        Assert.assertThrows(IllegalArgumentException::class.java) {
            RawRgbImage(ByteArray(2), 5, height)
        }
    }

    @Test
    fun createImage_zeroHeight_throwsIllegalArgumentException() {
        val height = 0

        Assert.assertThrows(IllegalArgumentException::class.java) {
            RawRgbImage(ByteArray(0), 5, height)
        }
    }

    @Test
    fun createImage_pixelArrayTooSmall_throwsIllegalArgumentException() {
        val pixels = ByteArray(5)
        val width = 2
        val height = 1

        Assert.assertThrows(IllegalArgumentException::class.java) {
            RawRgbImage(pixels, width, height)
        }
    }

    @Test
    fun createImage_pixelArrayTooLarge_throwsIllegalArgumentException() {
        val pixels = ByteArray(7)
        val width = 2
        val height = 1

        Assert.assertThrows(IllegalArgumentException::class.java) {
            RawRgbImage(pixels, width, height)
        }
    }

    @Test
    fun createImage_validDimensionsAndPixelArray_createsImage() {
        val width = 2
        val height = 3
        val pixels = ByteArray(width * height * 3)

        val image = RawRgbImage(pixels, width, height)

        Assert.assertEquals(width, image.width)
        Assert.assertEquals(height, image.height)
        Assert.assertArrayEquals(pixels, image.pixels)
    }
}
