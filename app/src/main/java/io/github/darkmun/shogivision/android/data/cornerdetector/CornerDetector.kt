package io.github.darkmun.shogivision.android.data.cornerdetector

import io.github.darkmun.shogivision.android.data.model.QuadrilateralCorners

interface CornerDetector {
    fun getCorners(image: ByteArray): QuadrilateralCorners?
}