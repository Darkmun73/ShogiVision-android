package io.github.darkmun.shogivision.android.data.cornerdetector

import io.github.darkmun.shogivision.android.data.model.QuadrilateralCorners

interface BoardCornerDetector {
    fun getCorners(image: ByteArray): QuadrilateralCorners?
}