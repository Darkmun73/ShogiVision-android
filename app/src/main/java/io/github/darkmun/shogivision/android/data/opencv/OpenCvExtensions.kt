package io.github.darkmun.shogivision.android.data.opencv

import io.github.darkmun.shogivision.android.data.model.Point2D
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Point
import org.opencv.imgproc.Imgproc

inline fun <T : Mat, R> T.use(block: (T) -> R): R {
    try {
        return block(this)
    } finally {
        this.release()
    }
}

fun Point.toPoint2DInt() = Point2D(x.toInt(), y.toInt())

fun ByteArray.toMat(): Mat = Mat(1, this.size, CvType.CV_8UC1).apply {
    put(0,0,this@toMat)
}

fun RawRgbImage.toMat(): Mat = Mat(height, width, CvType.CV_8UC3).apply {
    put(0, 0, pixels)
}

fun Mat.toRawRgbImage(isBgr: Boolean = true): RawRgbImage {
    Mat().use { rgbMat ->
        when {
            this.channels() == 1 -> Imgproc.cvtColor(this, rgbMat, Imgproc.COLOR_GRAY2RGB)
            this.channels() == 4 -> Imgproc.cvtColor(
                this,
                rgbMat,
                if (isBgr) Imgproc.COLOR_BGRA2RGB else Imgproc.COLOR_RGBA2RGB
            )
            this.channels() == 3 && isBgr -> Imgproc.cvtColor(this, rgbMat, Imgproc.COLOR_BGR2RGB)
            else -> this.copyTo(rgbMat)
        }

        if (rgbMat.depth() != CvType.CV_8U) {
            rgbMat.convertTo(rgbMat, CvType.CV_8U)
        }

        val bufferSize = (rgbMat.total() * rgbMat.channels()).toInt()
        val rgbBytes = ByteArray(bufferSize)
        rgbMat.get(0, 0, rgbBytes)

        val width = rgbMat.cols()
        val height = rgbMat.rows()

        return RawRgbImage(rgbBytes, width, height)
    }

}