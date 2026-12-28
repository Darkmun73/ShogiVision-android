package io.github.darkmun.shogivision.android.domain

import io.github.darkmun.shogivision.android.domain.failure.ReadFailure
import io.github.darkmun.shogivision.android.domain.model.Board
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage

interface BoardReader {
    suspend fun read(pureBoardImage: RawRgbImage): Result<Board, ReadFailure>
}