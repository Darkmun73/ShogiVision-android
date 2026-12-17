package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.darkmun.shogivision.android.data.opencv.use
import org.junit.Assert
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import org.opencv.android.OpenCVLoader
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint
import org.opencv.core.Point
import org.opencv.core.Scalar
import org.opencv.imgproc.Imgproc

@RunWith(AndroidJUnit4::class)
class ContourProcessorTest {
    private val contourProcessor = ContourProcessor()

    @Test
    fun findLargestContour_rectangleShape_returns4Points() {
        val image = byteArrayOf(
            0, 0, 0, 0, 0,
            0, -1, -1, -1, 0,
            0, -1, -1, -1, 0,
            0, -1, -1, -1, 0,
            0, -1, -1, -1, 0,
            0, 0, 0, 0, 0
        )
        val imageMat = Mat(6, 5, CvType.CV_8UC1).apply {
            put(0, 0, image)
        }
        val expected = listOf(Point(1.0, 1.0), Point(1.0, 4.0), Point(3.0, 1.0), Point(3.0, 4.0))

        val contour = imageMat.use { contourProcessor.findLargestContour(it) }

        val result = contour?.use {
            contour.toArray()
                .sortedWith(compareBy({ it.x }, { it.y }))
        }
        Assert.assertEquals(expected, result)
    }

    @Test
    fun findLargestContour_emptyImage_returnsNull() {
        val image = byteArrayOf(
            0, 0, 0,
            0, 0, 0,
            0, 0, 0,
        )
        val imageMat = Mat.zeros(3, 3, CvType.CV_8UC1).apply {
            put(0, 0, image)
        }

        val contour = imageMat.use { contourProcessor.findLargestContour(it) }

        Assert.assertNull(contour)
    }

    @Test
    fun findLargestContour_triangleShape_returnsExpectedContourPoints() {
        val imageMat = Mat.zeros(20, 20, CvType.CV_8UC1).apply {
            MatOfPoint(
                Point(3.0, 3.0), Point(3.0, 15.0), Point(15.0, 15.0)
            ).use { triangle ->
                Imgproc.fillPoly(this, listOf(triangle), Scalar(255.0))
            }
        }
        val expected = listOf(Point(3.0, 3.0), Point(3.0, 15.0), Point(15.0, 15.0))

        val contour = imageMat.use { contourProcessor.findLargestContour(it) }

        val result = contour?.use {
            contour.toArray()
                .sortedWith(compareBy({ it.x }, { it.y }))
        }
        Assert.assertEquals(expected, result)
    }

    @Test
    fun findLargestContour_multipleShapes_returnsLargestContour() {
        val imageMat = Mat.zeros(20, 20, CvType.CV_8UC1).apply {
            Imgproc.rectangle(this, Point(1.0, 1.0), Point(4.0, 4.0), Scalar(255.0), -1)
            Imgproc.rectangle(this, Point(8.0, 5.0), Point(16.0, 13.0), Scalar(255.0), -1)
        }
        val expected = listOf(Point(8.0, 5.0), Point(8.0, 13.0), Point(16.0, 5.0), Point(16.0, 13.0))

        val contour = imageMat.use { contourProcessor.findLargestContour(it) }

        val result = contour?.use {
            contour.toArray()
                .sortedWith(compareBy({ it.x }, { it.y }))
        }
        Assert.assertEquals(expected, result)
    }

    @Test
    fun approximateContour_quadrilateralShape_returnsExpectedApproximationPoints() {
        val corners = MatOfPoint(
            Point(4.0, 4.0), Point(2.0, 16.0), Point(15.0, 13.0), Point(15.0, 2.0)
        )
        val expected = corners.toList()
            .sortedWith(compareBy({ it.x }, { it.y }))
        val imageMat = Mat.zeros(20, 20, CvType.CV_8UC1).apply {
            corners.use { quadrilateralCorners ->
                Imgproc.fillPoly(this, listOf(quadrilateralCorners), Scalar(255.0))
            }
        }
        val contour = imageMat.use { contourProcessor.findLargestContour(it) }

        val approxPoints = contour?.use { contourProcessor.approximateContour(contour) }

        val result = approxPoints?.sortedWith(compareBy({ it.x }, { it.y }))
        Assert.assertEquals(expected, result)
    }

    companion object {
        @JvmStatic
        @BeforeClass
        fun loadOpenCv() {
            Assert.assertTrue("OpenCV initialization failed!", OpenCVLoader.initLocal())
        }
    }

}
