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

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as RawRgbImage

        if (width != other.width) return false
        if (height != other.height) return false
        if (!pixels.contentEquals(other.pixels)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = width
        result = 31 * result + height
        result = 31 * result + pixels.contentHashCode()
        return result
    }
}