package io.github.darkmun.shogivision.android.domain.usecase

import io.github.darkmun.shogivision.android.domain.BoardReader
import io.github.darkmun.shogivision.android.domain.BoardScanner
import io.github.darkmun.shogivision.android.domain.model.Board
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage

class DigitizeBoardFromImageUseCase(
    private val boardScanner: BoardScanner,
    private val boardReader: BoardReader
) {
    operator fun invoke(image: RawRgbImage): Board {
        val pureBoardImage = boardScanner.scan(image)
        val board = boardReader.read(pureBoardImage)
        return board
    }
}