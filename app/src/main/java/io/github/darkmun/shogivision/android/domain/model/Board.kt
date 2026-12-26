package io.github.darkmun.shogivision.android.domain.model

class Board(
    val filesCount: Int,
    val ranksCount: Int
) {
    private val board: List<MutableList<Piece?>>

    init {
        require(filesCount > 0) { "filesCount must be positive, got $filesCount" }
        require(ranksCount > 0) { "ranksCount must be positive, got $ranksCount" }

        board = List(ranksCount) { MutableList(filesCount) { null } }
    }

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