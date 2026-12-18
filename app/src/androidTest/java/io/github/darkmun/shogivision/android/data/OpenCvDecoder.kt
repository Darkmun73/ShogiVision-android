package io.github.darkmun.shogivision.android.data

import io.github.darkmun.shogivision.android.data.opencv.toMat
import io.github.darkmun.shogivision.android.data.opencv.use
import org.opencv.core.Mat
import org.opencv.imgcodecs.Imgcodecs

enum class ReadMode {
    Color,
    Grayscale
}

private fun ReadMode.toOpenCvFlag(): Int {
    return when(this) {
        ReadMode.Color -> Imgcodecs.IMREAD_COLOR
        ReadMode.Grayscale -> Imgcodecs.IMREAD_GRAYSCALE
    }
}

fun decodeImage(image: ByteArray, readMode: ReadMode): Mat {
    return image.toMat().use { encoded ->
        Imgcodecs.imdecode(encoded, readMode.toOpenCvFlag())
    }
}