package io.github.darkmun.shogivision.android.domain.usecase

import io.github.darkmun.shogivision.android.domain.BoardReader
import io.github.darkmun.shogivision.android.domain.BoardScanner
import io.github.darkmun.shogivision.android.domain.Result
import io.github.darkmun.shogivision.android.domain.failure.ReadFailure
import io.github.darkmun.shogivision.android.domain.failure.ScanFailure
import io.github.darkmun.shogivision.android.domain.model.Board
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import io.mockk.coEvery
import io.mockk.coVerifySequence
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DigitizeBoardFromImageUseCaseTest {

    @Test
    fun invoke_scansImageThenReadsScannedImage_returnsBoardFromReader() = runTest {
        val inputImage = RawRgbImage(ByteArray(3), width = 1, height = 1)
        val scannedImage = RawRgbImage(ByteArray(3), width = 1, height = 1)
        val expectedBoard = Board(listOf(listOf(null)))
        val boardScanner = mockk<BoardScanner>()
        val boardReader = mockk<BoardReader>()

        coEvery { boardScanner.scan(inputImage) } returns Result.Success(scannedImage)
        coEvery { boardReader.read(scannedImage) } returns Result.Success(expectedBoard)

        val result = DigitizeBoardFromImageUseCase(boardScanner, boardReader)(inputImage)

        assertEquals(Result.Success(expectedBoard), result)
        coVerifySequence {
            boardScanner.scan(inputImage)
            boardReader.read(scannedImage)
        }
    }

    @Test
    fun invoke_whenScanFails_returnsScanFailure() = runTest {
        val inputImage = RawRgbImage(ByteArray(3), width = 1, height = 1)
        val failure = ScanFailure.BoardNotFound
        val boardScanner = mockk<BoardScanner>()
        val boardReader = mockk<BoardReader>()
        coEvery { boardScanner.scan(inputImage) } returns Result.Failure(failure)

        val result = DigitizeBoardFromImageUseCase(boardScanner, boardReader)(inputImage)

        assertEquals(Result.Failure(failure), result)
        coVerifySequence {
            boardScanner.scan(inputImage)
        }
    }

    @Test
    fun invoke_whenReadFails_returnsReadFailure() = runTest {
        val inputImage = RawRgbImage(ByteArray(3), width = 1, height = 1)
        val scannedImage = RawRgbImage(ByteArray(3), width = 1, height = 1)
        val failure = ReadFailure.Internal("recognition failed")
        val boardScanner = mockk<BoardScanner>()
        val boardReader = mockk<BoardReader>()

        coEvery { boardScanner.scan(inputImage) } returns Result.Success(scannedImage)
        coEvery { boardReader.read(scannedImage) } returns Result.Failure(failure)

        val result = DigitizeBoardFromImageUseCase(boardScanner, boardReader)(inputImage)

        assertEquals(Result.Failure(failure), result)
        coVerifySequence {
            boardScanner.scan(inputImage)
            boardReader.read(scannedImage)
        }
    }
}
