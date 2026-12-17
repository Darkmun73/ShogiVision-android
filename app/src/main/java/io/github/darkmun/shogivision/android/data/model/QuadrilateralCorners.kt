package io.github.darkmun.shogivision.android.data.model

data class QuadrilateralCorners(
    val topLeftCorner: Point2D<Int>,
    val topRightCorner: Point2D<Int>,
    val bottomLeftCorner: Point2D<Int>,
    val bottomRightCorner: Point2D<Int>
)