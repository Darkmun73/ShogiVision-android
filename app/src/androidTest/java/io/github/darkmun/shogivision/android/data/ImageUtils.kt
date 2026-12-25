package io.github.darkmun.shogivision.android.data

import io.github.darkmun.shogivision.android.data.opencv.ReadMode
import io.github.darkmun.shogivision.android.data.opencv.decodeImage
import io.github.darkmun.shogivision.android.data.opencv.use
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import org.opencv.core.Mat
import org.opencv.imgproc.Imgproc

fun ByteArray.toRawRgbImage(): RawRgbImage =
    decodeImage(this, ReadMode.Color).use { bgr ->
        Mat().use { rgb ->
            Imgproc.cvtColor(bgr, rgb, Imgproc.COLOR_BGR2RGB)

            val size = rgb.rows() * rgb.cols() * 3
            val pixels = ByteArray(size)
            rgb.get(0, 0, pixels)
            RawRgbImage(
                pixels,
                width = rgb.cols(),
                height = rgb.rows()
            )
        }
    }

fun FloatArray.divBy(value: Float): FloatArray {
    for (i in indices) {
        this[i] /= value
    }
    return this
}