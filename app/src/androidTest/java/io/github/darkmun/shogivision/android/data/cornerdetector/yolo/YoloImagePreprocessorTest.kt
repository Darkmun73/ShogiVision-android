package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import org.opencv.android.OpenCVLoader
import org.opencv.core.CvException
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Scalar

@RunWith(AndroidJUnit4::class)
class YoloImagePreprocessorTest {
    private val delta = 1e-4f

    @Test
    fun prepareInput_imageSizeMatchesInputSize_returnsExpectedNchwValues() {
        val imageMat = Mat(2, 2, CvType.CV_8UC3, Scalar(30.0, 20.0, 10.0))
        val preprocessor = YoloImagePreprocessor(2, 2)
        val expected = floatArrayOf(
            10f, 10f, 10f, 10f,
            20f, 20f, 20f, 20f,
            30f, 30f, 30f, 30f
        ).divBy(255f)

        val result = try {
            preprocessor.prepareInput(imageMat)
        } finally {
            imageMat.release()
        }

        Assert.assertEquals(12, result.size)
        Assert.assertArrayEquals(expected, result, delta)
    }

    @Test
    fun prepareInput_imageSmallerThanInput_resizesToInputDimensions() {
        val imageMat = Mat(1, 2, CvType.CV_8UC3, Scalar(30.0, 20.0, 10.0))
        val preprocessor = YoloImagePreprocessor(4, 3)
        val inputPixelsNum = 4 * 3
        val expected = FloatArray(inputPixelsNum * 3) { index ->
            floatArrayOf(10f, 20f, 30f)[index / inputPixelsNum] / 255f
        }

        val result = try {
            preprocessor.prepareInput(imageMat)
        } finally {
            imageMat.release()
        }

        Assert.assertEquals(expected.size, result.size)
        Assert.assertArrayEquals(expected, result, delta)
    }

    @Test
    fun prepareInput_imageLargerThanInput_resizesToInputDimensions() {
        val imageMat = Mat(4, 3, CvType.CV_8UC3, Scalar(30.0, 20.0, 10.0))
        val preprocessor = YoloImagePreprocessor(2, 2)
        val expected = floatArrayOf(
            10f, 10f, 10f, 10f,
            20f, 20f, 20f, 20f,
            30f, 30f, 30f, 30f
        ).divBy(255f)

        val result = try {
            preprocessor.prepareInput(imageMat)
        } finally {
            imageMat.release()
        }

        Assert.assertEquals(expected.size, result.size)
        Assert.assertArrayEquals(expected, result, delta)
    }

    @Test
    fun prepareInput_bgrChannels_convertsToRgbOrder() {
        val bgrImageMat = Mat(1, 1, CvType.CV_8UC3, Scalar(30.0, 20.0, 10.0))
        val preprocessor = YoloImagePreprocessor(1, 1)
        val expected = floatArrayOf(10f, 20f, 30f).divBy(255f)

        val result = try {
            preprocessor.prepareInput(bgrImageMat)
        } finally {
            bgrImageMat.release()
        }

        Assert.assertArrayEquals(expected, result, delta)
    }

    @Test
    fun prepareInput_nonNormalizedPixels_normalizes() {
        val nonNormalizedMat = Mat(1, 1, CvType.CV_8UC3, Scalar(0.0, 128.0, 255.0))
        val preprocessor = YoloImagePreprocessor(1, 1)
        val expected = floatArrayOf(1f, 128f/255f, 0f)

        val result = try {
            preprocessor.prepareInput(nonNormalizedMat)
        } finally {
            nonNormalizedMat.release()
        }

        Assert.assertArrayEquals(expected, result, delta)
    }

    @Test
    fun prepareInput_multiplePixels_storesInNchwOrder() {
        val imageBytes = byteArrayOfUBytes(
            255u, 0u, 0u,
            0u, 0u, 255u,
            0u, 255u, 0u,
            255u, 255u, 255u,
        )
        val imageMat = Mat(2, 2, CvType.CV_8UC3).apply {
            put(0, 0, imageBytes)
        }
        val preprocessor = YoloImagePreprocessor(2, 2)
        val expected = floatArrayOf(
            0f, 1f, 0f, 1f,
            0f, 0f, 1f, 1f,
            1f, 0f, 0f, 1f
        )

        val result: FloatArray = try {
            preprocessor.prepareInput(imageMat)
        } finally { imageMat.release() }

        Assert.assertArrayEquals(expected, result, delta)
    }

    @Test
    fun prepareInput_emptyImage_throwsCvException() {
        val imageMat = Mat(0, 0, CvType.CV_8UC3).apply {
            put(0,0,byteArrayOf())
        }
        val preprocessor = YoloImagePreprocessor(2, 2)


        Assert.assertThrows(CvException::class.java) {
            try {
                preprocessor.prepareInput(imageMat)
            } finally { imageMat.release() }
        }
    }

    companion object {
        @JvmStatic
        @BeforeClass
        fun loadOpenCv() {
            Assert.assertTrue(
                "OpenCV initialization failed!",
                OpenCVLoader.initLocal()
            )
        }
    }
}

@OptIn(ExperimentalUnsignedTypes::class)
private fun byteArrayOfUBytes(vararg elements: UByte): ByteArray {
    return elements.toByteArray()
}

private fun FloatArray.divBy(value: Float): FloatArray {
    for (i in indices) {
        this[i] /= value
    }
    return this
}
