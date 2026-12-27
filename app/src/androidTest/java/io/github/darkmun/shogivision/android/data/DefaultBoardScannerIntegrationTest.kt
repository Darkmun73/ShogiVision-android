package io.github.darkmun.shogivision.android.data

import android.content.Context
import android.util.Log
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel
import io.github.darkmun.shogivision.android.data.cornerdetector.BoardCornerDetector
import io.github.darkmun.shogivision.android.data.cornerdetector.yolo.YoloCornerDetector
import io.github.darkmun.shogivision.android.data.cornerdetector.yolo.YoloV8LiteRtSingleSeg
import io.github.darkmun.shogivision.android.data.model.Point2D
import io.github.darkmun.shogivision.android.data.model.QuadrilateralCorners
import io.github.darkmun.shogivision.android.data.opencv.OpenCvTest
import io.github.darkmun.shogivision.android.data.opencv.toMat
import io.github.darkmun.shogivision.android.data.opencv.use
import io.github.darkmun.shogivision.android.domain.Result
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import org.junit.After
import org.junit.Assert
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import org.opencv.android.OpenCVLoader
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

@RunWith(AndroidJUnit4::class)
class DefaultBoardScannerIntegrationTest: OpenCvTest() {
    private val testAssetManager = InstrumentationRegistry.getInstrumentation().context.assets
    private lateinit var compiledModel: CompiledModel
    private lateinit var segmenter: YoloV8LiteRtSingleSeg
    private lateinit var cornerDetector: YoloCornerDetector
    private lateinit var defaultBoardScanner: DefaultBoardScanner

    @Before
    fun setUp() {
        val assetManager = ApplicationProvider.getApplicationContext<Context>().assets
        compiledModel = CompiledModel.create(assetManager, FileNames.BOARD_SEGMENTER_MODEL, CompiledModel.Options(Accelerator.CPU))
        segmenter = YoloV8LiteRtSingleSeg(compiledModel)
        cornerDetector = YoloCornerDetector(segmenter)
        defaultBoardScanner = DefaultBoardScanner(cornerDetector)
    }

    @After
    fun tearDown() {
        compiledModel.close()
        segmenter.close()
    }

    @Test
    fun scan_cornersFound_returnsWarpedImage() {
        val boardImage = testAssetManager
            .readBytes(FileNames.SHOGIBOARD_FOR_WARP)
            .toRawRgbImage()
        val warpedBoardImageReference = testAssetManager
            .readBytes(FileNames.SHOGIBOARD_WARPED_PERSPECTIVE)
            .toRawRgbImage()
        val warpedReferenceMat = warpedBoardImageReference.toMat().use { warpedReferenceMat ->
            Mat().apply {
                Imgproc.resize(warpedReferenceMat, this, Size(1152.0, 1152.0))
            }
        }

        val scanResult = defaultBoardScanner.scan(boardImage)

        Assert.assertTrue(scanResult is Result.Success)
        val warpedResult = (scanResult as Result.Success).data
        val warpedResultMat = warpedResult.toMat().use { warpedResultMat ->
            Mat().apply {
                Imgproc.resize(warpedResultMat, this, Size(1152.0, 1152.0))
            }
        }
        val ssim = computeSlidingWindowSsim(warpedResultMat, warpedReferenceMat)
        Log.d("Test", "SSIM: $ssim")
        Assert.assertTrue(ssim > 0.9)
//        val image = RawRgbImage(
//            pixels = ByteArray(5 * 5 * 3) { it.toByte() },
//            width = 5,
//            height = 5
//        )
//        val corners = QuadrilateralCorners(
//            topLeftCorner = Point2D(1, 1),
//            topRightCorner = Point2D(3, 1),
//            bottomLeftCorner = Point2D(1, 3),
//            bottomRightCorner = Point2D(3, 3)
//        )
//        val detector = FixedCornerDetector(corners)
//        val scanner = DefaultBoardScanner(detector)
//
//        val result = scanner.scan(image)
//
//        assertEquals(3, result.width)
//        assertEquals(3, result.height)
//        assertNotSame(image, result)
    }

//    private class FixedCornerDetector(
//        private val corners: QuadrilateralCorners
//    ) : BoardCornerDetector {
//        override fun getCorners(image: RawRgbImage) = corners
//    }
}
