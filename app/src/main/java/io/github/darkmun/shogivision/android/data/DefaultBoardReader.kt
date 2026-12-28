package io.github.darkmun.shogivision.android.data

import io.github.darkmun.shogivision.android.data.recognizer.PieceRecognizer
import io.github.darkmun.shogivision.android.domain.BoardReader
import io.github.darkmun.shogivision.android.domain.Result
import io.github.darkmun.shogivision.android.domain.failure.ReadFailure
import io.github.darkmun.shogivision.android.domain.model.Board
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import org.opencv.core.CvException
import javax.inject.Inject

class DefaultBoardReader @Inject constructor(
    private val pieceRecognizer: PieceRecognizer
): BoardReader {
    override suspend fun read(pureBoardImage: RawRgbImage): Result<Board, ReadFailure> {
        return try {
            val pieces = pieceRecognizer.recognizeBoard(pureBoardImage)
            val board = Board(pieces)
            Result.Success(board)
        } catch (e: CvException) {
            Result.Failure(ReadFailure.Internal(e.message))
        }
    }
}