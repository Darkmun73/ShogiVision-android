package io.github.darkmun.shogivision.android.domain

import io.github.darkmun.shogivision.android.domain.failure.ScanFailure
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage

interface BoardScanner {
    suspend fun scan(image: RawRgbImage): Result<RawRgbImage, ScanFailure>
}