package io.github.darkmun.shogivision.android.data.recognizer.litert

import io.github.darkmun.shogivision.android.domain.model.Direction
import io.github.darkmun.shogivision.android.domain.model.PieceType

object PieceOutputInfoMapper {
    val pieceTypeMap: Array<PieceType?> = arrayOf(
        PieceType.PAWN,
        PieceType.BISHOP,
        PieceType.ROOK,
        PieceType.LANCE,
        PieceType.KNIGHT,
        PieceType.SILVER,
        PieceType.GOLD,
        PieceType.KING,
        null,

        PieceType.PROMOTED_PAWN,
        PieceType.PROMOTED_LANCE,
        PieceType.PROMOTED_KNIGHT,
        PieceType.PROMOTED_SILVER,
        PieceType.PROMOTED_BISHOP,
        PieceType.PROMOTED_ROOK
    )

    val pieceDirectionMap: Array<Direction?> = arrayOf(
        Direction.UP,
        Direction.DOWN,
        null
    )
}