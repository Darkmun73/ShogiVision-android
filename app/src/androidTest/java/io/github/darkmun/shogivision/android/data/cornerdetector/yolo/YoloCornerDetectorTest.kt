package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel
import io.github.darkmun.shogivision.android.data.FileNames
import io.github.darkmun.shogivision.android.data.model.QuadrilateralCorners
import io.github.darkmun.shogivision.android.data.model.Point2D
import io.github.darkmun.shogivision.android.data.ReadMode
import io.github.darkmun.shogivision.android.data.decodeImage
import io.github.darkmun.shogivision.android.data.opencv.use
import io.github.darkmun.shogivision.android.data.readBytes
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import org.opencv.android.OpenCVLoader
import org.opencv.core.Mat
import org.opencv.imgcodecs.Imgcodecs
import org.opencv.imgproc.Imgproc
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt

@RunWith(AndroidJUnit4::class)
class YoloCornerDetectorTest {
    private val testAssetManager = InstrumentationRegistry.getInstrumentation().context.assets
    private lateinit var compiledModel: CompiledModel
    private lateinit var segmenter: YoloV8LiteRtSingleSeg
    private lateinit var cornerDetector: YoloCornerDetector

    @Before
    fun setUp() {
        val assetManager = ApplicationProvider.getApplicationContext<Context>().assets
        compiledModel = CompiledModel.create(assetManager, FileNames.MODEL, CompiledModel.Options(Accelerator.CPU))
        segmenter = YoloV8LiteRtSingleSeg(compiledModel)
        cornerDetector = YoloCornerDetector(segmenter)

    }

    @After
    fun tearDown() {
        compiledModel.close()
        segmenter.close()
    }

    @Test
    fun getCorners_boardOnImage_errorLessThan2Percent() {
        val rawRgbImage = testAssetManager
            .readBytes(FileNames.SHOGIBOARD)
            .toRawRgbImage()
        val expectedCorners = QuadrilateralCorners(
            topLeftCorner = Point2D(332, 493),
            topRightCorner = Point2D(1471, 472),
            bottomRightCorner = Point2D(1703, 1915),
            bottomLeftCorner = Point2D(46, 1917)
        )

        val resultCorners = cornerDetector.getCorners(rawRgbImage)

        Assert.assertNotNull("Corner was not found on image", resultCorners)
        val error = calculateNormalizedError(resultCorners!!, expectedCorners)
        Assert.assertTrue(error < 0.02)
    }

    @Test
    fun getCorners_boardPartOnImage_errorLessThan2Percent() {
        val rawRgbImage = testAssetManager
            .readBytes(FileNames.SHOGIBOARD_PART)
            .toRawRgbImage()
        val expectedCorners = QuadrilateralCorners(
            topLeftCorner = Point2D(304, 0),
            topRightCorner = Point2D(2088 , 0),
            bottomRightCorner = Point2D(2227, 960),
            bottomLeftCorner = Point2D(232, 1026)
        )

        val resultCorners = cornerDetector.getCorners(rawRgbImage)

        Assert.assertNotNull("Corner was not found on image", resultCorners)
        val error = calculateNormalizedError(resultCorners!!, expectedCorners)
        Assert.assertTrue(error < 0.02)
    }

    @Test
    fun getCorners_noBoardOnImage_returnsNull() {
        val rawRgbImage = testAssetManager
            .readBytes(FileNames.NOBOARD)
            .toRawRgbImage()

        val resultCorners = cornerDetector.getCorners(rawRgbImage)

        Assert.assertNull(resultCorners)
    }

    @Test
    fun getCorners_lowResolutionBoardOnImage_errorLessThan2Percent() {
        val rawRgbImage = testAssetManager
            .readBytes(FileNames.SHOGIBOARD_LOW_RESOLUTION)
            .toRawRgbImage()
        val expectedCorners = QuadrilateralCorners(
            topLeftCorner = Point2D(66, 99),
            topRightCorner = Point2D(294 , 95),
            bottomRightCorner = Point2D(341, 383),
            bottomLeftCorner = Point2D(9, 384)
        )

        val resultCorners = cornerDetector.getCorners(rawRgbImage)

        Assert.assertNotNull("Corner was not found on image", resultCorners)
        val error = calculateNormalizedError(resultCorners!!, expectedCorners)
        Assert.assertTrue(error < 0.02)
    }

    private fun calculateNormalizedError(corners1: QuadrilateralCorners, corners2: QuadrilateralCorners): Double {
        val points1 = listOf(
            corners1.topLeftCorner,
            corners1.topRightCorner,
            corners1.bottomRightCorner,
            corners1.bottomLeftCorner
        )
        val points2 = listOf(
            corners2.topLeftCorner,
            corners2.topRightCorner,
            corners2.bottomRightCorner,
            corners2.bottomLeftCorner
        )

        val meanDistance = points1.zip(points2)
            .map { [p1, p2] ->
                hypot(
                    (p1.x - p2.x).toDouble(),
                    (p1.y - p2.y).toDouble()
                )
            }
            .average()

        var doubleArea = 0.0
        for (i in points2.indices) {
            val current = points2[i]
            val next = points2[(i + 1) % points2.size]
            doubleArea += (current.x * next.y) - (next.x * current.y)
        }
        val area = abs(doubleArea) / 2.0
        val scale = sqrt(area)

        if (scale < 1e-6) return if (meanDistance < 1e-6) 0.0 else 1.0

        val normalizedError = meanDistance / scale
        return normalizedError.coerceIn(0.0, 1.0)
    }

    private fun ByteArray.toRawRgbImage(): RawRgbImage =
        decodeImage(this, ReadMode.Color).use { bgr ->
            Mat().use { rgb ->
                Imgproc.cvtColor(bgr, rgb, Imgproc.COLOR_BGR2RGB)

                val size = rgb.rows() * rgb.cols() * 3
                val pixels = ByteArray(size)
                rgb.get(0, 0, pixels)
                RawRgbImage(
                    pixels,
                    width = rgb.cols(),
                    height = rgb.rows()
                )
            }
        }

    companion object {
        @JvmStatic
        @BeforeClass
        fun loadOpenCv() {
            Assert.assertTrue("OpenCV initialization failed!", OpenCVLoader.initLocal())
        }
    }
}