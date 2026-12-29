package io.github.darkmun.shogivision.android.domain.model

import org.junit.Assert
import org.junit.Test

class BoardTest {
    @Test
    fun createBoard_emptyBoard_throwsIllegalArgumentException() {
        Assert.assertThrows(IllegalArgumentException::class.java) {
            Board(emptyList())
        }
    }

    @Test
    fun createBoard_firstRankIsEmpty_throwsIllegalArgumentException() {
        Assert.assertThrows(IllegalArgumentException::class.java) {
            Board(listOf(mutableListOf()))
        }
    }

    @Test
    fun createBoard_nonEmptyBoard_setsRanksAndFilesCounts() {
        val board = Board(
            listOf(
                mutableListOf(null, null, null),
                mutableListOf(null, null, null)
            )
        )

        Assert.assertEquals(2, board.rowsCount)
        Assert.assertEquals(3, board.columnsCount)
    }

    @Test
    fun getPiece_coordinatesAreOutOfBoardBounds_throwsIllegalArgumentException() {
        val board = createBoard(9, 9)

        Assert.assertThrows(IllegalArgumentException::class.java) {
            board.getPiece(-1, 5)
        }
        Assert.assertThrows(IllegalArgumentException::class.java) {
            board.getPiece(5, -1)
        }
        Assert.assertThrows(IllegalArgumentException::class.java) {
            board.getPiece(10, 5)
        }
        Assert.assertThrows(IllegalArgumentException::class.java) {
            board.getPiece(5, 10)
        }
    }

    @Test
    fun getPiece_thereIsNoPiece_returnsNull() {
        val board = createBoard(9, 9)

        val piece = board.getPiece(5, 5)

        Assert.assertNull(piece)
    }

    @Test
    fun setPiece_coordinatesAreOutOfBoardBounds_throwsIllegalArgumentException() {
        val board = createBoard(9, 9)
        val piece = Piece(PieceType.PAWN, Direction.UP)

        Assert.assertThrows(IllegalArgumentException::class.java) {
            board.setPiece(-1, 5, piece)
        }
        Assert.assertThrows(IllegalArgumentException::class.java) {
            board.setPiece(5, -1, piece)
        }
        Assert.assertThrows(IllegalArgumentException::class.java) {
            board.setPiece(10, 5, piece)
        }
        Assert.assertThrows(IllegalArgumentException::class.java) {
            board.setPiece(5, 10, piece)
        }
    }

    @Test
    fun setAndGetPiece_atValidCoordinates_returnsSamePiece() {
        val board = createBoard(9, 9)
        val newPiece = Piece(PieceType.PAWN, Direction.UP)

        board.setPiece(5, 5, newPiece)
        val gottenPiece = board.getPiece(5, 5)

        Assert.assertEquals(newPiece, gottenPiece)
    }

    @Test
    fun setAndGetPiece_atBoardCorners_returnsSamePiece() {
        val board = createBoard(files = 3, ranks = 2)
        val firstCornerPiece = Piece(PieceType.PAWN, Direction.UP)
        val lastCornerPiece = Piece(PieceType.KNIGHT, Direction.DOWN)

        board.setPiece(1, 1, firstCornerPiece)
        board.setPiece(board.columnsCount, board.rowsCount, lastCornerPiece)
        val gottenFirstCornerPiece = board.getPiece(1, 1)
        val gottenLastCornerPiece = board.getPiece(board.columnsCount, board.rowsCount)

        Assert.assertEquals(firstCornerPiece, gottenFirstCornerPiece)
        Assert.assertEquals(lastCornerPiece, gottenLastCornerPiece)
    }

    @Test
    fun setPiece_cellAlreadyContainsPiece_replacesPiece() {
        val board = createBoard(9, 9)
        val originalPiece = Piece(PieceType.PAWN, Direction.UP)
        val replacementPiece = Piece(PieceType.LANCE, Direction.DOWN)

        board.setPiece(5, 5, originalPiece)
        board.setPiece(5, 5, replacementPiece)

        Assert.assertEquals(replacementPiece, board.getPiece(5, 5))
    }

    private fun createBoard(files: Int, ranks: Int): Board =
        Board(List(ranks) { MutableList(files) { null } })
}
