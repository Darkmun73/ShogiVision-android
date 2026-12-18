package io.github.darkmun.shogivision.android.data.cornerdetector

import io.github.darkmun.shogivision.android.data.model.QuadrilateralCorners
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage

interface BoardCornerDetector {
    fun getCorners(image: RawRgbImage): QuadrilateralCorners?
}