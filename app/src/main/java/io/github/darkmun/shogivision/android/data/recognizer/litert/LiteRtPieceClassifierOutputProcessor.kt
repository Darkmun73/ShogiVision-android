package io.github.darkmun.shogivision.android.data.recognizer.litert

import io.github.darkmun.shogivision.android.data.recognizer.PositionedPiece
import io.github.darkmun.shogivision.android.domain.model.Piece

class LiteRtPieceClassifierOutputProcessor(
    private val boardGridWidth: Int,
    private val boardGridHeight: Int,
    private val pieceTypeClasses: Int,
    private val pieceDirectionClasses: Int
) {

    fun processPiecesFromOutputs(
        pieceTypeOutput: FloatArray,
        pieceDirectionOutput: FloatArray
    ): List<PositionedPiece> {
        val pieces = mutableListOf<PositionedPiece>()
        for (rank in 0 until boardGridHeight) {
            for (file in 0 until boardGridWidth) {
                val squareStartPieceTypeIndex = (rank * boardGridWidth + file) * pieceTypeClasses
                val bestPieceTypeIndex = findBestClassIndex(
                    squareStartPieceTypeIndex,
                    pieceTypeOutput,
                    pieceTypeClasses
                )
                // TODO: maybe it's better keep recognizedPieceType
                //  even if recognizedPieceDirection is null
                val recognizedPieceType =
                    PieceOutputInfoMapper.pieceTypeMap[bestPieceTypeIndex] ?: continue

                val squareStartPieceDirectionIndex = (rank * boardGridWidth + file) * pieceDirectionClasses
                val bestPieceDirectionIndex = findBestClassIndex(
                    squareStartPieceDirectionIndex,
                    pieceDirectionOutput,
                    pieceDirectionClasses
                )
                val recognizedPieceDirection =
                    PieceOutputInfoMapper.pieceDirectionMap[bestPieceDirectionIndex] ?: continue

                val recognizedPiece = Piece(recognizedPieceType, recognizedPieceDirection)
                val positionedRecognizedPiece = PositionedPiece(recognizedPiece, file, rank)
                pieces.add(positionedRecognizedPiece)
            }
        }
        return pieces
    }

    private fun findBestClassIndex(squareStartIndex: Int, output: FloatArray, classesNum: Int): Int {
        var indexArgMax = squareStartIndex
        var maxProbability = output[squareStartIndex]
        for (index in 1 until classesNum) {
            val outputIndex = squareStartIndex + index
            if (output[outputIndex] > maxProbability) {
                maxProbability = output[outputIndex]
                indexArgMax = outputIndex
            }
        }
        return indexArgMax - squareStartIndex
    }
}