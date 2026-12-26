package io.github.darkmun.shogivision.android.domain.model

class Board(
    boardPieces: List<List<Piece?>>
) {
    private val board: List<MutableList<Piece?>> = boardPieces.map { it.toMutableList() }

    init {
        require(board.isNotEmpty() && board.first().isNotEmpty()) { "Board is empty" }
    }
    val ranksCount = board.size
    val filesCount = board.first().size

    fun getPiece(file: Int, rank: Int): Piece? {
        requireValidCoordinates(file, rank)

        return board[rank-1][file-1]
    }

    fun setPiece(file: Int, rank: Int, piece: Piece) {
        requireValidCoordinates(file, rank)

        board[rank-1][file-1] = piece
    }

    private fun requireValidCoordinates(file: Int, rank: Int) {
        require(file in 1..filesCount) { "File ($file) out of board bounds" }
        require(rank in 1..ranksCount) { "Rank ($rank) out of board bounds" }
    }
}