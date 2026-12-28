package io.github.darkmun.shogivision.android.data

import io.github.darkmun.shogivision.android.data.cornerdetector.BoardCornerDetector
import io.github.darkmun.shogivision.android.domain.Result
import io.github.darkmun.shogivision.android.domain.failure.ScanFailure
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.opencv.core.CvException

class DefaultBoardScannerTest {

    @Test
    fun scan_whenCornersNotFound_returnsOriginalImage() = runTest {
        val image = RawRgbImage(ByteArray(2 * 2 * 3), width = 2, height = 2)
        val detector = NullCornerDetector()
        val scanner = DefaultBoardScanner(detector)

        val result = scanner.scan(image)

        assertEquals(Result.Failure(ScanFailure.BoardNotFound), result)
    }

    @Test
    fun scan_whenCornerDetectionThrows_returnsInternalFailure() = runTest {
        val image = RawRgbImage(ByteArray(2 * 2 * 3), width = 2, height = 2)
        val detector = ThrowingCornerDetector()
        val scanner = DefaultBoardScanner(detector)

        val result = scanner.scan(image)

        assertEquals(Result.Failure(ScanFailure.Internal("corner detection failed")), result)
    }

    private class NullCornerDetector : BoardCornerDetector {

        override suspend fun getCorners(image: RawRgbImage) = null
    }

    private class ThrowingCornerDetector : BoardCornerDetector {

        override suspend fun getCorners(image: RawRgbImage): Nothing = throw CvException("corner detection failed")
    }
}
