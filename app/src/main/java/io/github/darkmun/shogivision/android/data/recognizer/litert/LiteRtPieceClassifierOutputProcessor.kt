package io.github.darkmun.shogivision.android.data.recognizer.litert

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
    ): List<List<Piece?>> =
        List(boardGridHeight) { row ->
            List(boardGridWidth) { column ->
                val squareIndex = row * boardGridWidth + column
                val squareStartPieceTypeIndex = squareIndex * pieceTypeClasses
                val bestPieceTypeIndex = findBestClassIndex(
                    squareStartPieceTypeIndex,
                    pieceTypeOutput,
                    pieceTypeClasses
                )
                val recognizedPieceType = PieceOutputInfoMapper.pieceTypeMap[bestPieceTypeIndex]
                    ?: return@List null

                val squareStartPieceDirectionIndex = squareIndex * pieceDirectionClasses
                val bestPieceDirectionIndex = findBestClassIndex(
                    squareStartPieceDirectionIndex,
                    pieceDirectionOutput,
                    pieceDirectionClasses
                )
                val recognizedPieceDirection = PieceOutputInfoMapper.pieceDirectionMap[bestPieceDirectionIndex]
                    ?: return@List null

                Piece(recognizedPieceType, recognizedPieceDirection)
            }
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
