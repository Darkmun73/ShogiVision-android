package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import io.github.darkmun.shogivision.android.data.cornerdetector.BoardCornerDetector
import io.github.darkmun.shogivision.android.data.model.QuadrilateralCorners
import io.github.darkmun.shogivision.android.data.opencv.toMat
import io.github.darkmun.shogivision.android.data.opencv.toPoint2DInt
import io.github.darkmun.shogivision.android.data.opencv.use
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.opencv.core.Mat
import org.opencv.core.Point
import javax.inject.Inject

/** YOLOv8 segmentation based board corner detector. The model path is a filesystem path. */
class YoloCornerDetector @Inject constructor(
    private val yoloSingleSegmenter: YoloV8LiteRtSingleSeg,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : BoardCornerDetector {
    private val counterProcessor = ContourProcessor()

    override suspend fun getCorners(image: RawRgbImage): QuadrilateralCorners? = withContext(dispatcher) {
        val corners = image.toMat().use { imageMat ->
            val mask = yoloSingleSegmenter.segment(imageMat)
                ?: return@withContext null
            mask.use { getCornersFromMask(mask) }
        }
        corners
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
}