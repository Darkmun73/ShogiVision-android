package io.github.darkmun.shogivision.android.ui.vision

import io.github.darkmun.shogivision.android.domain.model.Board
import io.github.darkmun.shogivision.android.domain.model.Direction
import io.github.darkmun.shogivision.android.domain.model.Piece
import io.github.darkmun.shogivision.android.domain.model.PieceType


val BoardExample = Board(List(9) { List(9) { null } }).apply {
    //pawns
    for (file in 1..9) {
        setPiece(file, 3, Piece(PieceType.PAWN, Direction.DOWN))
        setPiece(file, 7, Piece(PieceType.PAWN, Direction.UP))
    }

    //rooks and bishops
    setPiece(2, 2, Piece(PieceType.ROOK, Direction.DOWN))
    setPiece(8, 2, Piece(PieceType.BISHOP, Direction.DOWN))
    setPiece(2, 8, Piece(PieceType.BISHOP, Direction.UP))
    setPiece(8, 8, Piece(PieceType.ROOK, Direction.UP))

    //other pieces
    val backRank = listOf(
        PieceType.LANCE,  // file = 1
        PieceType.KNIGHT, // file = 2
        PieceType.SILVER, // file = 3
        PieceType.GOLD,   // file = 4
        PieceType.KING,   // file = 5
        PieceType.GOLD,   // file = 6
        PieceType.SILVER, // file = 7
        PieceType.KNIGHT, // file = 8
        PieceType.LANCE   // file = 9
    )
    backRank.forEachIndexed { index, type ->
        val file = index + 1
        setPiece(file, 1, Piece(type, Direction.DOWN))
        setPiece(file, 9, Piece(type, Direction.UP))
    }
}