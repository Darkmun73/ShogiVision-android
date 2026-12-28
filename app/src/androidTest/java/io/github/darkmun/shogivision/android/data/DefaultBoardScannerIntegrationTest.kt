package io.github.darkmun.shogivision.android.data

import android.content.Context
import android.util.Log
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel
import io.github.darkmun.shogivision.android.data.cornerdetector.yolo.YoloCornerDetector
import io.github.darkmun.shogivision.android.data.cornerdetector.yolo.YoloV8LiteRtSingleSeg
import io.github.darkmun.shogivision.android.data.opencv.OpenCvTest
import io.github.darkmun.shogivision.android.data.opencv.toMat
import io.github.darkmun.shogivision.android.data.opencv.use
import io.github.darkmun.shogivision.android.di.ModelAssets
import io.github.darkmun.shogivision.android.domain.Result
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

@RunWith(AndroidJUnit4::class)
class DefaultBoardScannerIntegrationTest: OpenCvTest() {
    private val testAssetManager = InstrumentationRegistry.getInstrumentation().context.assets
    private lateinit var compiledModel: CompiledModel
    private lateinit var segmenter: YoloV8LiteRtSingleSeg
    private lateinit var defaultBoardScanner: DefaultBoardScanner

    @Before
    fun setUp() {
        val assetManager = ApplicationProvider.getApplicationContext<Context>().assets
        compiledModel = CompiledModel.create(assetManager, ModelAssets.BOARD_SEGMENTER, CompiledModel.Options(Accelerator.CPU))
        segmenter = YoloV8LiteRtSingleSeg(compiledModel)
    }

    @After
    fun tearDown() {
        compiledModel.close()
        segmenter.close()
    }

    @Test
    fun scan_cornersFound_returnsWarpedImage() = runTest {
        val cornerDetector = YoloCornerDetector(segmenter, StandardTestDispatcher(testScheduler))
        defaultBoardScanner = DefaultBoardScanner(
            cornerDetector,
            PerspectiveWarper(StandardTestDispatcher(testScheduler))
        )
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
    }
}
