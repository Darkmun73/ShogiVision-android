package io.github.darkmun.shogivision.android.domain.model

class Board(
    boardPieces: List<List<Piece?>>
) {
    private val board: List<MutableList<Piece?>> = boardPieces.map { it.toMutableList() }

    init {
        require(board.isNotEmpty() && board.first().isNotEmpty()) { "Board is empty" }
    }
    val rowsCount = board.size
    val columnsCount = board.first().size

    fun getPiece(column: Int, row: Int): Piece? {
        requireValidCoordinates(column, row)

        return board[row-1][column-1]
    }

    fun setPiece(column: Int, row: Int, piece: Piece) {
        requireValidCoordinates(column, row)

        board[row-1][column-1] = piece
    }

    private fun requireValidCoordinates(column: Int, row: Int) {
        require(column in 1..columnsCount) { "Column ($column) out of board bounds" }
        require(row in 1..rowsCount) { "Row ($row) out of board bounds" }
    }
}