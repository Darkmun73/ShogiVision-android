package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.darkmun.shogivision.android.data.model.Point2D
import io.github.darkmun.shogivision.android.data.opencv.use
import org.junit.Assert
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import org.opencv.android.OpenCVLoader
import org.opencv.core.CvType
import org.opencv.core.Mat

@RunWith(AndroidJUnit4::class)
class YoloMaskDecoderTest {
    @Test
    fun createMask_prototypeOutputSizeDoesNotMatch_throwsIllegalArgumentException() {
        val imageWidth = 2; val imageHeight = 2
        val decoder = YoloMaskDecoder(maskCount = 2, maskWidth = 2, maskHeight = 2)
        val detection = defaultDetection(0f, 0f, 2f, 2f, floatArrayOf(1f, 1f))

        Assert.assertThrows(IllegalArgumentException::class.java) {
            decoder.createMask(detection, FloatArray(7), imageWidth, imageHeight)
        }
    }

    @Test
    fun createMask_positiveLogit_returnsWhiteMaskInsideBoxAndBlackOutside() {
        val imageWidth = 3; val imageHeight = 2
        val decoder = YoloMaskDecoder(maskCount = 1, maskWidth = 2, maskHeight = 2)
        val detection = defaultDetection(1f, 0f, 3f, 2f, floatArrayOf(1f))
        val expected = byteArrayOf(
            0, -1, -1,
            0, -1, -1
        )

        val mask = decoder.createMask(detection, FloatArray(4) { 1f }, imageWidth, imageHeight)

        mask?.use {
            assertMatByteArrayEquals(expected, imageHeight, imageWidth, mask)
        } ?: Assert.fail("There is no mask")
    }

    @Test
    fun createMask_negativeLogit_returnsBlackMask() {
        val imageWidth = 2; val imageHeight = 2
        val decoder = YoloMaskDecoder(maskCount = 1, maskWidth = 2, maskHeight = 2)
        val detection = defaultDetection(0f, 0f, 2f, 2f, floatArrayOf(1f))
        val expected = byteArrayOf(
            0, 0,
            0, 0
        )

        val mask = decoder.createMask(detection, FloatArray(4) { -1f }, imageWidth, imageHeight)

        mask?.use {
            assertMatByteArrayEquals(expected, imageHeight, imageWidth, mask)
        } ?: Assert.fail("There is no mask")
    }

    @Test
    fun createMask_multiplePrototypes_sumsWeightedLogitsBeforeThresholding() {
        val imageWidth = 2; val imageHeight = 2
        val decoder = YoloMaskDecoder(maskCount = 2, maskWidth = 2, maskHeight = 2)
        val detection = defaultDetection(0f, 0f, 2f, 2f, floatArrayOf(1f, -1f))
        val prototypeOutput = floatArrayOf(
            2f, 1f, 0f, -1f, // prototype 0
            1f, 2f, 0f, -1f  // prototype 1
        )
        val expected = byteArrayOf(
            -1, 0,
            0, 0
        )

        val mask = decoder.createMask(detection, prototypeOutput, imageWidth, imageHeight)

        mask?.use {
            assertMatByteArrayEquals(expected, imageHeight, imageWidth, mask)
        } ?: Assert.fail("There is no mask")
    }

    @Test
    fun createMask_zeroLogit_pixelAtThresholdRemainsBlack() {
        val imageWidth = 2; val imageHeight = 2
        val decoder = YoloMaskDecoder(maskCount = 1, maskWidth = 2, maskHeight = 2)
        val detection = defaultDetection(0f, 0f, 2f, 2f, floatArrayOf(1f))
        val expected = ByteArray(4)

        val mask = decoder.createMask(detection, FloatArray(4), imageWidth, imageHeight)

        mask?.use {
            assertMatByteArrayEquals(expected, imageHeight, imageWidth, mask)
        } ?: Assert.fail("There is no mask")
    }

    @Test
    fun createMask_fractionalBox_roundsOutwardToCoverIntersectedPixels() {
        val imageWidth = 4; val imageHeight = 4
        val decoder = YoloMaskDecoder(maskCount = 1, maskWidth = 4, maskHeight = 4)
        val detection = defaultDetection(1.2f, 1.2f, 2.2f, 2.2f, floatArrayOf(1f))
        val expected = byteArrayOf(
            0, 0, 0, 0,
            0, 0, 0, 0,
            0, 0, -1, 0,
            0, 0, 0, 0
        )

        val mask = decoder.createMask(detection, FloatArray(16) { 1f }, imageWidth, imageHeight)

        mask?.use {
            assertMatByteArrayEquals(expected, imageHeight, imageWidth, mask)
        } ?: Assert.fail("There is no mask")
    }

    @Test
    fun createMask_boxPartiallyOutsideImage_clampsToImageBounds() {
        val imageWidth = 3; val imageHeight = 3
        val decoder = YoloMaskDecoder(maskCount = 1, maskWidth = 3, maskHeight = 3)
        val detection = defaultDetection(-1f, -1f, 2f, 2f, floatArrayOf(1f))
        val expected = byteArrayOf(
            -1, -1, 0,
            -1, -1, 0,
            0, 0, 0
        )

        val mask = decoder.createMask(detection, FloatArray(9) { 1f }, imageWidth, imageHeight)

        mask?.use {
            assertMatByteArrayEquals(expected, imageHeight, imageWidth, mask)
        } ?: Assert.fail("There is no mask")
    }

    @Test
    fun createMask_emptyClippedBox_returnsNull() {
        val imageWidth = 2; val imageHeight = 2
        val decoder = YoloMaskDecoder(maskCount = 1, maskWidth = 1, maskHeight = 1)
        val detection = defaultDetection(5f, 5f, 6f, 6f, floatArrayOf(1f))

        val mask = decoder.createMask(detection, floatArrayOf(1f), imageWidth, imageHeight)

        Assert.assertNull(mask)
    }

    private fun defaultDetection(x1: Float, y1: Float, x2: Float, y2: Float, coefficients: FloatArray) =
        Detection(Box(Point2D(x1, y1), Point2D(x2, y2)), 1f, 0, coefficients)

    private fun assertMatByteArrayEquals(expectedByteArray: ByteArray, expectedRows: Int, expectedCols: Int, actual: Mat?) {
        val actualByteArray = ByteArray(expectedRows * expectedCols)
        actual?.get(0, 0, actualByteArray)

        Assert.assertEquals(expectedRows, actual?.rows())
        Assert.assertEquals(expectedCols, actual?.cols())
        Assert.assertEquals(CvType.CV_8UC1, actual?.type())
        Assert.assertArrayEquals(expectedByteArray, actualByteArray)
    }

    companion object {
        @JvmStatic
        @BeforeClass
        fun loadOpenCv() {
            Assert.assertTrue("OpenCV initialization failed!", OpenCVLoader.initLocal())
        }
    }
}
