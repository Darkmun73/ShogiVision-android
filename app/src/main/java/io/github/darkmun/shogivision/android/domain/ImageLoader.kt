package io.github.darkmun.shogivision.android.domain

import io.github.darkmun.shogivision.android.domain.failure.ImageLoadFailure
import io.github.darkmun.shogivision.android.domain.model.ImageSource
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage

interface ImageLoader {
    suspend fun load(source: ImageSource): Result<RawRgbImage, ImageLoadFailure>
}