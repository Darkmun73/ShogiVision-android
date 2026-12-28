package io.github.darkmun.shogivision.android.data

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.darkmun.shogivision.android.data.model.Point2D
import io.github.darkmun.shogivision.android.data.model.QuadrilateralCorners
import io.github.darkmun.shogivision.android.data.opencv.OpenCvTest
import io.github.darkmun.shogivision.android.data.opencv.toMat
import io.github.darkmun.shogivision.android.data.opencv.use
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

@RunWith(AndroidJUnit4::class)
class PerspectiveWarperTest: OpenCvTest() {

    private val testAssetManager = InstrumentationRegistry.getInstrumentation().context.assets

    @Test
    fun warpPerspective_cornersWithinImage_SsimMetricMoreThan90Percent() = runTest {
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
        val corners = QuadrilateralCorners(
            topLeftCorner = Point2D(218, 345 ),
            topRightCorner = Point2D(1622, 379 ),
            bottomRightCorner = Point2D(1709, 2101),
            bottomLeftCorner = Point2D(141, 2132)
        )
        val perspectiveWarper = PerspectiveWarper(StandardTestDispatcher(testScheduler))

        val warpedResult = perspectiveWarper.warpPerspective(corners, boardImage)

        val warpedResultMat = warpedResult.toMat().use { warpedResultMat ->
            Mat().apply {
                Imgproc.resize(warpedResultMat, this, Size(1152.0, 1152.0))
            }
        }
        val ssim = computeSlidingWindowSsim(warpedResultMat, warpedReferenceMat)
        Log.d("Test", "SSIM: $ssim")
        Assert.assertTrue(ssim > 0.9)
    }

    @Test
    fun warpPerspective_cornersOnCornersOfImage_SsimMetricMoreThan95Percent() = runTest {
        val boardImage = testAssetManager
            .readBytes(FileNames.SHOGIBOARD_WARPED_PERSPECTIVE)
            .toRawRgbImage()
        val warpedBoardImageReference = testAssetManager
            .readBytes(FileNames.SHOGIBOARD_WARPED_PERSPECTIVE)
            .toRawRgbImage()
        val warpedReferenceMat = warpedBoardImageReference.toMat().use { warpedReferenceMat ->
            Mat().apply {
                Imgproc.resize(warpedReferenceMat, this, Size(1152.0, 1152.0))
            }
        }
        val corners = QuadrilateralCorners(
            topLeftCorner = Point2D(0, 0 ),
            topRightCorner = Point2D(boardImage.width - 1, 0 ),
            bottomRightCorner = Point2D(boardImage.width - 1, boardImage.height - 1),
            bottomLeftCorner = Point2D(0, boardImage.height - 1)
        )
        val perspectiveWarper = PerspectiveWarper(StandardTestDispatcher(testScheduler))

        val warpedResult = perspectiveWarper.warpPerspective(corners, boardImage)

        val warpedResultMat = warpedResult.toMat().use { warpedResultMat ->
            Mat().apply {
                Imgproc.resize(warpedResultMat, this, Size(1152.0, 1152.0))
            }
        }
        val ssim = computeSlidingWindowSsim(warpedResultMat, warpedReferenceMat)
        Log.d("Test", "SSIM: $ssim")
        Assert.assertTrue(ssim > 0.95)
    }
}
