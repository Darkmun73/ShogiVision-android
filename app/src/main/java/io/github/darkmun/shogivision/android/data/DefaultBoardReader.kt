package io.github.darkmun.shogivision.android.data

import io.github.darkmun.shogivision.android.data.recognizer.PieceRecognizer
import io.github.darkmun.shogivision.android.domain.BoardReader
import io.github.darkmun.shogivision.android.domain.model.Board
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage

class DefaultBoardReader(
    private val pieceRecognizer: PieceRecognizer
): BoardReader {
    override fun read(pureBoardImage: RawRgbImage): Board {
        val pieces = pieceRecognizer.recognizeBoard(pureBoardImage)
        return Board(pieces)
    }
}