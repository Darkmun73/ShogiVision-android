package io.github.darkmun.shogivision.android.domain.usecase

import io.github.darkmun.shogivision.android.domain.BoardReader
import io.github.darkmun.shogivision.android.domain.BoardScanner
import io.github.darkmun.shogivision.android.domain.model.Board
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifySequence
import org.junit.Assert.assertSame
import org.junit.Test

class DigitizeBoardFromImageUseCaseTest {

    @Test
    fun invoke_scansImageThenReadsScannedImage_returnsBoardFromReader() {
        val inputImage = RawRgbImage(ByteArray(3), width = 1, height = 1)
        val scannedImage = RawRgbImage(ByteArray(3), width = 1, height = 1)
        val expectedBoard = Board(listOf(listOf(null)))
        val boardScanner = mockk<BoardScanner>()
        val boardReader = mockk<BoardReader>()

        every { boardScanner.scan(inputImage) } returns scannedImage
        every { boardReader.read(scannedImage) } returns expectedBoard

        val result = DigitizeBoardFromImageUseCase(boardScanner, boardReader)(inputImage)

        assertSame(expectedBoard, result)
        verifySequence {
            boardScanner.scan(inputImage)
            boardReader.read(scannedImage)
        }
    }
}
