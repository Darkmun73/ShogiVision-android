package io.github.darkmun.shogivision.android.data.recognizer

import io.github.darkmun.shogivision.android.domain.model.Piece

data class PositionedPiece(
    val piece: Piece,
    val file: Int,
    val rank: Int
)
