package io.github.darkmun.shogivision.android.data.recognizer.litert

import io.github.darkmun.shogivision.android.domain.model.Piece
import org.junit.Assert
import org.junit.Test

class LiteRtPieceClassifierOutputProcessorTest {

    @Test
    fun processPiecesFromOutputs_singleSquare_returnsMostLikelyPiece() {
        val processor = LiteRtPieceClassifierOutputProcessor(
            boardGridWidth = 1,
            boardGridHeight = 1,
            pieceTypeClasses = 15,
            pieceDirectionClasses = 3
        )
        val pieceTypeOutput = FloatArray(15).apply {
            this[1] = 0.8f
        }
        val pieceDirectionOutput = FloatArray(3).apply {
            this[1] = 0.9f
        }
        val expectedPieces = listOf(
            listOf(
                Piece(
                    PieceOutputInfoMapper.pieceTypeMap[1]!!,
                    PieceOutputInfoMapper.pieceDirectionMap[1]!!
                )
            )
        )

        val result = processor.processPiecesFromOutputs(pieceTypeOutput, pieceDirectionOutput)

        Assert.assertEquals(expectedPieces, result)
    }

    @Test
    fun processPiecesFromOutputs_noPieceTypeClass_returnsEmptyList() {
        val processor = LiteRtPieceClassifierOutputProcessor(
            boardGridWidth = 1,
            boardGridHeight = 1,
            pieceTypeClasses = 15,
            pieceDirectionClasses = 3
        )
        val nullPieceTypeIndex = 8
        val pieceTypeOutput = FloatArray(15).apply {
            this[nullPieceTypeIndex] = 1f
        }
        val pieceDirectionOutput = FloatArray(3)
        val expectedPieces = listOf(listOf(null))

        val result = processor.processPiecesFromOutputs(pieceTypeOutput, pieceDirectionOutput)

        Assert.assertEquals(expectedPieces, result)
    }

    @Test
    fun processPiecesFromOutputs_noPieceDirectionClass_returnsEmptyList() {
        val processor = LiteRtPieceClassifierOutputProcessor(
            boardGridWidth = 1,
            boardGridHeight = 1,
            pieceTypeClasses = 15,
            pieceDirectionClasses = 3
        )
        val nullPieceDirectionIndex = 2
        val pieceTypeOutput = FloatArray(15)
        val pieceDirectionOutput = FloatArray(3).apply {
            this[nullPieceDirectionIndex] = 1f
        }
        val expectedPieces = listOf(listOf(null))

        val result = processor.processPiecesFromOutputs(pieceTypeOutput, pieceDirectionOutput)

        Assert.assertEquals(expectedPieces, result)
    }

    @Test
    fun processPiecesFromOutputs_multipleSquares_returnsPieceForEachSquare() {
        val processor = LiteRtPieceClassifierOutputProcessor(
            boardGridWidth = 2,
            boardGridHeight = 2,
            pieceTypeClasses = 15,
            pieceDirectionClasses = 3
        )
        val pieceTypeOutput = FloatArray(2 * 2 * 15).apply {
            this[0 * 15 + 0] = 1f
            this[1 * 15 + 1] = 1f
            this[2 * 15 + 2] = 1f
            this[3 * 15 + 3] = 1f
        }
        val pieceDirectionOutput = FloatArray(2 * 2 * 3).apply {
            this[0 * 3 + 0] = 1f
            this[1 * 3 + 1] = 1f
            this[2 * 3 + 0] = 1f
            this[3 * 3 + 1] = 1f
        }
        val expectedPieces = listOf(
            listOf(
                Piece(PieceOutputInfoMapper.pieceTypeMap[0]!!, PieceOutputInfoMapper.pieceDirectionMap[0]!!),
                Piece(PieceOutputInfoMapper.pieceTypeMap[1]!!, PieceOutputInfoMapper.pieceDirectionMap[1]!!)
            ),
            listOf(
                Piece(PieceOutputInfoMapper.pieceTypeMap[2]!!, PieceOutputInfoMapper.pieceDirectionMap[0]!!),
                Piece(PieceOutputInfoMapper.pieceTypeMap[3]!!, PieceOutputInfoMapper.pieceDirectionMap[1]!!)
            )
        )

        val result = processor.processPiecesFromOutputs(pieceTypeOutput, pieceDirectionOutput)

        Assert.assertEquals(expectedPieces, result)
    }

    @Test
    fun processPiecesFromOutputs_recognizesNullPieceTypeInSquare_returnNullOnThisSquare() {
        val processor = LiteRtPieceClassifierOutputProcessor(
            boardGridWidth = 2,
            boardGridHeight = 2,
            pieceTypeClasses = 15,
            pieceDirectionClasses = 3
        )
        val pieceTypeOutput = FloatArray(2 * 2 * 15).apply {
            this[0 * 15 + 0] = 1f
            this[1 * 15 + 1] = 1f
            this[2 * 15 + 2] = 1f
            this[3 * 15 + 8] = 1f
        }
        val pieceDirectionOutput = FloatArray(2 * 2 * 3).apply {
            this[0 * 3 + 0] = 1f
            this[1 * 3 + 1] = 1f
            this[2 * 3 + 0] = 1f
            this[3 * 3 + 1] = 1f
        }
        val expectedPieces = listOf(
            listOf(
                Piece(PieceOutputInfoMapper.pieceTypeMap[0]!!, PieceOutputInfoMapper.pieceDirectionMap[0]!!),
                Piece(PieceOutputInfoMapper.pieceTypeMap[1]!!, PieceOutputInfoMapper.pieceDirectionMap[1]!!)
            ),
            listOf(
                Piece(PieceOutputInfoMapper.pieceTypeMap[2]!!, PieceOutputInfoMapper.pieceDirectionMap[0]!!),
                null
            )
        )

        val result = processor.processPiecesFromOutputs(pieceTypeOutput, pieceDirectionOutput)

        Assert.assertEquals(expectedPieces, result)
    }
}
