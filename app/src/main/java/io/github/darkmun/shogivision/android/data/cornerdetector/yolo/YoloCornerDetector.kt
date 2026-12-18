package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import io.github.darkmun.shogivision.android.data.cornerdetector.BoardCornerDetector
import io.github.darkmun.shogivision.android.data.model.QuadrilateralCorners
import io.github.darkmun.shogivision.android.data.opencv.ReadMode
import io.github.darkmun.shogivision.android.data.opencv.decodeImage
import io.github.darkmun.shogivision.android.data.opencv.toPoint2DInt
import io.github.darkmun.shogivision.android.data.opencv.use
import org.opencv.core.Mat
import org.opencv.core.Point

/** YOLOv8 segmentation based board corner detector. The model path is a filesystem path. */
class YoloCornerDetector(
    private val yoloSingleSegmenter: YoloV8LiteRtSingleSeg
) : BoardCornerDetector {
    private val counterProcessor = ContourProcessor()

    @Synchronized
    override fun getCorners(image: ByteArray): QuadrilateralCorners? {
        require(image.isNotEmpty()) { "Image is empty" }
        return decodeImage(image, ReadMode.Color).use { source ->
            require(!source.empty()) { "Could not decode image" }
            val mask = yoloSingleSegmenter.segment(source)
                ?: return null
            mask.use { getCornersFromMask(mask) }
        }
    }

    private fun getCornersFromMask(mask: Mat): QuadrilateralCorners? {
        val largestContour = counterProcessor.findLargestContour(mask)
            ?: return null
        val polygonPoints = counterProcessor.approximateContour(largestContour)
        return createCorners(polygonPoints)
    }

    private fun createCorners(points: List<Point>): QuadrilateralCorners? {
        if (points.size != 4) return null

        val upperPoints = points.sortedBy { it.y }.take(2).sortedBy { it.x }
        val lowerPoints = points.sortedByDescending { it.y }.take(2).sortedBy { it.x }
        return QuadrilateralCorners(
            topLeftCorner = upperPoints[0].toPoint2DInt(),
            topRightCorner = upperPoints[1].toPoint2DInt(),
            bottomLeftCorner = lowerPoints[0].toPoint2DInt(),
            bottomRightCorner = lowerPoints[1].toPoint2DInt(),
        )
    }

//    //TODO: do i need minus 1
//    private fun fullImageCorners(width: Int, height: Int) =
//        Corners(
//            topLeftCorner = Point2D(0, 0),
//            topRightCorner = Point2D(width-1, 0),
//            bottomLeftCorner = Point2D(0, height-1),
//            bottomRightCorner = Point2D(width-1, height-1)
//        )
}