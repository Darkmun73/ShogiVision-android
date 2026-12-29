package io.github.darkmun.shogivision.android.data

import io.github.darkmun.shogivision.android.data.recognizer.PieceRecognizer
import io.github.darkmun.shogivision.android.domain.Result
import io.github.darkmun.shogivision.android.domain.failure.ReadFailure
import io.github.darkmun.shogivision.android.domain.model.Piece
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.opencv.core.CvException

class DefaultBoardReaderTest {

    @Test
    fun read_whenBoardRecognized_returnsBoard() = runTest {
        val image = RawRgbImage(ByteArray(3), width = 1, height = 1)
        val recognizedPieces: List<List<Piece?>> = listOf(listOf(null))
        val recognizer = mockk<PieceRecognizer>()
        coEvery { recognizer.recognizeBoard(image) } returns recognizedPieces
        val reader = DefaultBoardReader(recognizer)

        val result = reader.read(image)

        assertTrue(result is Result.Success)
        val board = (result as Result.Success).data
        assertEquals(1, board.rowsCount)
        assertEquals(1, board.columnsCount)
        coVerify { recognizer.recognizeBoard(image) }
    }

    @Test
    fun read_whenRecognitionThrows_returnsInternalFailure() = runTest {
        val image = RawRgbImage(ByteArray(3), width = 1, height = 1)
        val recognizer = mockk<PieceRecognizer>()
        coEvery { recognizer.recognizeBoard(image) } throws CvException("recognition failed")
        val reader = DefaultBoardReader(recognizer)

        val result = reader.read(image)

        assertEquals(Result.Failure(ReadFailure.Internal("recognition failed")), result)
        coVerify { recognizer.recognizeBoard(image) }
    }
}
