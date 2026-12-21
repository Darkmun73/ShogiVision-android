package io.github.darkmun.shogivision.android.data.recognizer

import io.github.darkmun.shogivision.android.domain.model.RawRgbImage

interface PieceRecognizer {
    fun recognizeBoard(boardImage: RawRgbImage): List<PositionedPiece>
}