package io.github.darkmun.shogivision.android.domain

import io.github.darkmun.shogivision.android.domain.model.Board
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage

interface BoardReader {
    fun read(pureBoardImage: RawRgbImage): Board
}