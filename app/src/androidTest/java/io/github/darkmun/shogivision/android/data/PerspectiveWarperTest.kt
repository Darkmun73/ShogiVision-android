package io.github.darkmun.shogivision.android.data

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.darkmun.shogivision.android.data.model.Point2D
import io.github.darkmun.shogivision.android.data.model.QuadrilateralCorners
import io.github.darkmun.shogivision.android.data.opencv.toMat
import io.github.darkmun.shogivision.android.data.opencv.use
import org.junit.Assert
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import org.opencv.android.OpenCVLoader
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Scalar
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

@RunWith(AndroidJUnit4::class)
class PerspectiveWarperTest {

    private val testAssetManager = InstrumentationRegistry.getInstrumentation().context.assets

    @Test
    fun warpPerspective_cornersWithinImage_SsimMetricMoreThan90Percent() {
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
        val perspectiveWarper = PerspectiveWarper()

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
    fun warpPerspective_cornersOnCornersOfImage_SsimMetricMoreThan95Percent() {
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
        val perspectiveWarper = PerspectiveWarper()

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

    private fun computeSlidingWindowSsim(i1: Mat, i2: Mat): Double {
        val c1 = 6.5025   // (0.01 * 255)^2
        val c2 = 58.5225  // (0.03 * 255)^2

        val d = CvType.CV_64F
        val mat1 = Mat(); val mat2 = Mat()
        i1.convertTo(mat1, d)
        i2.convertTo(mat2, d)

        val mat1Sq = Mat(); val mat2Sq = Mat(); val mat1Mat2 = Mat()
        Core.multiply(mat1, mat1, mat1Sq)
        Core.multiply(mat2, mat2, mat2Sq)
        Core.multiply(mat1, mat2, mat1Mat2)

        val mu1 = Mat(); val mu2 = Mat()
        val gaussSize = Size(11.0, 11.0)
        Imgproc.GaussianBlur(mat1, mu1, gaussSize, 1.5)
        Imgproc.GaussianBlur(mat2, mu2, gaussSize, 1.5)

        val mu1Sq = Mat(); val mu2Sq = Mat(); val mu1Mu2 = Mat()
        Core.multiply(mu1, mu1, mu1Sq)
        Core.multiply(mu2, mu2, mu2Sq)
        Core.multiply(mu1, mu2, mu1Mu2)

        val sigma1Sq = Mat(); val sigma2Sq = Mat(); val sigma12 = Mat()
        Imgproc.GaussianBlur(mat1Sq, sigma1Sq, gaussSize, 1.5)
        Core.subtract(sigma1Sq, mu1Sq, sigma1Sq)

        Imgproc.GaussianBlur(mat2Sq, sigma2Sq, gaussSize, 1.5)
        Core.subtract(sigma2Sq, mu2Sq, sigma2Sq)

        Imgproc.GaussianBlur(mat1Mat2, sigma12, gaussSize, 1.5)
        Core.subtract(sigma12, mu1Mu2, sigma12)

        val t1 = Mat(); val t2 = Mat(); val t3 = Mat()
        Core.multiply(mu1Mu2, Scalar.all(2.0), t1)
        Core.add(t1, Scalar.all(c1), t1)

        Core.multiply(sigma12, Scalar.all(2.0), t2)
        Core.add(t2, Scalar.all(c2), t2)

        Core.multiply(t1, t2, t3) // t3 = числитель

        Core.add(mu1Sq, mu2Sq, t1)
        Core.add(t1, Scalar.all(c1), t1)

        Core.add(sigma1Sq, sigma2Sq, t2)
        Core.add(t2, Scalar.all(c2), t2)

        val denominator = Mat()
        Core.multiply(t1, t2, denominator)

        val ssimMap = Mat()
        Core.divide(t3, denominator, ssimMap)

        val meanScalar = Core.mean(ssimMap)
        val channels = i1.channels()
        var avgSsim = 0.0
        for (c in 0 until channels) {
            avgSsim += meanScalar.`val`[c]
        }
        avgSsim /= channels

        listOf(
            mat1, mat2, mat1Sq, mat2Sq, mat1Mat2,
            mu1, mu2, mu1Sq, mu2Sq, mu1Mu2,
            sigma1Sq, sigma2Sq, sigma12,
            t1, t2, t3, denominator, ssimMap
        ).forEach { it.release() }

        return avgSsim
    }

    companion object {
        @JvmStatic
        @BeforeClass
        fun loadOpenCv() {
            Assert.assertTrue("OpenCV initialization failed!", OpenCVLoader.initLocal())
        }
    }
}
