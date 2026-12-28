package io.github.darkmun.shogivision.android.data.recognizer

import io.github.darkmun.shogivision.android.domain.model.Piece
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage

interface PieceRecognizer {
    suspend fun recognizeBoard(boardImage: RawRgbImage): List<List<Piece?>>
}