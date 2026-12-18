package io.github.darkmun.shogivision.android.data.opencv

import io.github.darkmun.shogivision.android.data.model.Point2D
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Point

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