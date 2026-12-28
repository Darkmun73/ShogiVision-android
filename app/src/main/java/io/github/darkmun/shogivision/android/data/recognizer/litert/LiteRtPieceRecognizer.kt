package io.github.darkmun.shogivision.android.data.recognizer.litert

import com.google.ai.edge.litert.CompiledModel
import com.google.ai.edge.litert.TensorBuffer
import io.github.darkmun.shogivision.android.data.recognizer.PieceRecognizer
import io.github.darkmun.shogivision.android.domain.model.Piece
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val BOARD_GRID_WIDTH = 9
private const val BOARD_GRID_HEIGHT = 9
private const val BOARD_SQUARES = BOARD_GRID_WIDTH * BOARD_GRID_HEIGHT
private const val PIECE_TYPES = 15
private const val PIECE_DIRECTIONS = 3

class LiteRtPieceRecognizer(
    private val model: CompiledModel,
    inputNamePieces: String,
    outputNamePieceType: String,
    outputNamePieceDirection: String,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
): PieceRecognizer, AutoCloseable {
    private val inputShape: List<Int> = model.getInputTensorType(inputNamePieces).layout?.dimensions
    ?: error("Model input '$inputNamePieces' has no shape information")
    private val pieceTypeShape: List<Int> = model.getOutputTensorType(outputNamePieceType).layout?.dimensions
        ?: error("Model output '$outputNamePieceType' has no shape information")
    private val pieceDirectionShape: List<Int> = model.getOutputTensorType(outputNamePieceDirection).layout?.dimensions
        ?: error("Model output '$outputNamePieceDirection' has no shape information")
    private val inputs: List<TensorBuffer> = model.createInputBuffers()
    private val outputs: List<TensorBuffer> = model.createOutputBuffers()

    init {
        require(inputShape.size == 4 && inputShape[0] == BOARD_SQUARES && inputShape[3] == 1) {
            "Expected [1, width, height, 1] input, got $inputShape"
        }
        require(pieceTypeShape.size == 2 && pieceTypeShape[0] == BOARD_SQUARES && pieceTypeShape[1] == PIECE_TYPES)
        require(pieceDirectionShape.size == 2 && pieceDirectionShape[0] == BOARD_SQUARES && pieceDirectionShape[1] == PIECE_DIRECTIONS)
        require(inputs.size == 1 && outputs.size == 2)
    }

    private val inputPieceWidth: Int = inputShape[1]
    private val inputPieceHeight: Int = inputShape[2]

    private val boardPreprocessor = LiteRtBoardPreprocessor(
        inputPieceWidth,
        inputPieceHeight,
        BOARD_GRID_WIDTH,
        BOARD_GRID_HEIGHT
    )

    private val outputProcessor = LiteRtPieceClassifierOutputProcessor(
        BOARD_GRID_WIDTH,
        BOARD_GRID_HEIGHT,
        PIECE_TYPES,
        PIECE_DIRECTIONS
    )

    @Volatile
    private var isClosed = false

    override suspend fun recognizeBoard(boardImage: RawRgbImage): List<List<Piece?>> = withContext(dispatcher) {
        val prepared = boardPreprocessor.prepareInput(boardImage)
        val (pieceTypeOutput, pieceDirectionOutput) = sortOutput(runInference(prepared))

        outputProcessor.processPiecesFromOutputs(pieceTypeOutput, pieceDirectionOutput)
    }


    @Synchronized
    private fun runInference(input: FloatArray): Pair<FloatArray, FloatArray> {
        inputs[0].writeFloat(input)
        model.run(inputs, outputs)
        return outputs[0].readFloat() to outputs[1].readFloat()
    }

    private fun sortOutput(outputPair: Pair<FloatArray, FloatArray>): Pair<FloatArray, FloatArray> =
        if (outputPair.first.size == BOARD_SQUARES * PIECE_TYPES) {
            outputPair
        } else {
            outputPair.second to outputPair.first
        }

    @Synchronized
    override fun close() {
        if (isClosed) return
        isClosed = true

        inputs.forEach(TensorBuffer::close)
        outputs.forEach(TensorBuffer::close)
    }
}