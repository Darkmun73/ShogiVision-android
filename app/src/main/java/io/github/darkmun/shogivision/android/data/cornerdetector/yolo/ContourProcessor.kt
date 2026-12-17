package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.imgproc.Imgproc

class ContourProcessor {

    /** Requires binary image */
    fun findLargestContour(image: Mat): MatOfPoint? {
        require(image.type() == CvType.CV_8UC1) { "Image must be CV_8UC1 type" }
        val contours = ArrayList<MatOfPoint>()
        val hierarchy = Mat() //TODO: not needed?
        try {
            Imgproc.findContours(image, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)
            val foundContour = contours.maxByOrNull(::contourPerimeter) ?: return null
            return MatOfPoint().apply {
                foundContour.copyTo(this)
            }
        } finally {
            hierarchy.release()
            contours.forEach { it.release() }
        }
    }

    private fun contourPerimeter(contour: MatOfPoint): Double {
        val curve = MatOfPoint2f(*contour.toArray())
        return try {
            Imgproc.arcLength(curve, true)
        } finally {
            curve.release()
        }
    }

    fun approximateContour(contour: MatOfPoint): List<Point> {
        val curve = MatOfPoint2f(*contour.toArray())
        val approximation = MatOfPoint2f()
        try {
            val perimeter = Imgproc.arcLength(curve, true)
            Imgproc.approxPolyDP(curve, approximation, 0.02 * perimeter, true)
            return approximation.toArray().toList()
        } finally {
            curve.release()
            approximation.release()
        }
    }
}