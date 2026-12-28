package io.github.darkmun.shogivision.android.data

import io.github.darkmun.shogivision.android.data.model.QuadrilateralCorners
import io.github.darkmun.shogivision.android.data.opencv.toMat
import io.github.darkmun.shogivision.android.data.opencv.toRawRgbImage
import io.github.darkmun.shogivision.android.data.opencv.use
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import kotlin.math.hypot
import kotlin.math.max

class PerspectiveWarper(
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    suspend fun warpPerspective(corners: QuadrilateralCorners, image: RawRgbImage): RawRgbImage = withContext(dispatcher) {
        val tl = corners.topLeftCorner
        val tr = corners.topRightCorner
        val br = corners.bottomRightCorner
        val bl = corners.bottomLeftCorner

        val widthA = hypot((br.x - bl.x).toDouble(), (br.y - bl.y).toDouble())
        val widthB = hypot((tr.x - tl.x).toDouble(), (tr.y - tl.y).toDouble())
        val maxWidth = max(widthA.toInt(), widthB.toInt())

        val heightA = hypot((tr.x - br.x).toDouble(), (tr.y - br.y).toDouble())
        val heightB = hypot((tl.x - bl.x).toDouble(), (tl.y - bl.y).toDouble())
        val maxHeight = max(heightA.toInt(), heightB.toInt())

        val srcPoints = MatOfPoint2f(
            Point(tl.x.toDouble(), tl.y.toDouble()),
            Point(tr.x.toDouble(), tr.y.toDouble()),
            Point(br.x.toDouble(), br.y.toDouble()),
            Point(bl.x.toDouble(), bl.y.toDouble())
        )

        val dstPoints = MatOfPoint2f(
            Point(0.0, 0.0),
            Point((maxWidth - 1).toDouble(), 0.0),
            Point((maxWidth - 1).toDouble(), (maxHeight - 1).toDouble()),
            Point(0.0, (maxHeight - 1).toDouble())
        )

        val perspectiveMatrix: Mat
        try {
            perspectiveMatrix = Imgproc.getPerspectiveTransform(srcPoints, dstPoints)
        } finally {
            srcPoints.release()
            dstPoints.release()
        }

        perspectiveMatrix.use {
            image.toMat().use { imageMat ->
                Mat().apply {
                    Imgproc.warpPerspective(
                        imageMat,
                        this,
                        perspectiveMatrix,
                        Size(maxWidth.toDouble(), maxHeight.toDouble())
                    )
                }.toRawRgbImage(false)
            }
        }
    }
}