package io.github.darkmun.shogivision.android.data

import io.github.darkmun.shogivision.android.data.recognizer.PieceRecognizer
import io.github.darkmun.shogivision.android.domain.Result
import io.github.darkmun.shogivision.android.domain.failure.ReadFailure
import io.github.darkmun.shogivision.android.domain.model.Piece
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.opencv.core.CvException

class DefaultBoardReaderTest {

    @Test
    fun read_whenBoardRecognized_returnsBoard() {
        val image = RawRgbImage(ByteArray(3), width = 1, height = 1)
        val recognizedPieces: List<List<Piece?>> = listOf(listOf(null))
        val recognizer = mockk<PieceRecognizer>()
        every { recognizer.recognizeBoard(image) } returns recognizedPieces
        val reader = DefaultBoardReader(recognizer)

        val result = reader.read(image)

        assertTrue(result is Result.Success)
        val board = (result as Result.Success).data
        assertEquals(1, board.ranksCount)
        assertEquals(1, board.filesCount)
        verify { recognizer.recognizeBoard(image) }
    }

    @Test
    fun read_whenRecognitionThrows_returnsInternalFailure() {
        val image = RawRgbImage(ByteArray(3), width = 1, height = 1)
        val recognizer = mockk<PieceRecognizer>()
        every { recognizer.recognizeBoard(image) } throws CvException("recognition failed")
        val reader = DefaultBoardReader(recognizer)

        val result = reader.read(image)

        assertEquals(Result.Failure(ReadFailure.Internal("recognition failed")), result)
        verify { recognizer.recognizeBoard(image) }
    }
}
