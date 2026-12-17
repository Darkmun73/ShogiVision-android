package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import io.github.darkmun.shogivision.android.data.model.Point2D

data class Detection(
    val box: Box,
    val score: Float,
    val classId: Int,
    val maskCoefficients: FloatArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Detection

        if (score != other.score) return false
        if (classId != other.classId) return false
        if (box != other.box) return false
        if (!maskCoefficients.contentEquals(other.maskCoefficients)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = score.hashCode()
        result = 31 * result + classId
        result = 31 * result + box.hashCode()
        result = 31 * result + maskCoefficients.contentHashCode()
        return result
    }
}

data class Box(
    val firstCorner: Point2D<Float>,
    val secondCorner: Point2D<Float>
)
