package io.github.darkmun.shogivision.android.domain.model

data class RawRgbImage(
    val pixels: ByteArray,
    val width: Int,
    val height: Int
) {
    init {
        require(width > 0 && height > 0) {
            "Width and height must be > 0. Was: width = $width, height = $height"
        }
        require(pixels.size == width * height * 3) {
            "Number of pixels does not much width and height"
        }
    }
}