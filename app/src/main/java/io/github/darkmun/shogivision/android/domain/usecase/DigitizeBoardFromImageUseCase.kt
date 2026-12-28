package io.github.darkmun.shogivision.android.domain.usecase

import io.github.darkmun.shogivision.android.domain.BoardReader
import io.github.darkmun.shogivision.android.domain.BoardScanner
import io.github.darkmun.shogivision.android.domain.Result
import io.github.darkmun.shogivision.android.domain.failure.AppFailure
import io.github.darkmun.shogivision.android.domain.flatMap
import io.github.darkmun.shogivision.android.domain.model.Board
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import javax.inject.Inject

class DigitizeBoardFromImageUseCase @Inject constructor(
    private val boardScanner: BoardScanner,
    private val boardReader: BoardReader
) {
    suspend operator fun invoke(image: RawRgbImage): Result<Board, AppFailure> {
        return boardScanner.scan(image).flatMap { pureBoardImage ->
            boardReader.read(pureBoardImage)
        }
    }
}