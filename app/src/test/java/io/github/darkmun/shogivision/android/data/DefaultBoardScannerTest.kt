package io.github.darkmun.shogivision.android.data

import io.github.darkmun.shogivision.android.data.cornerdetector.BoardCornerDetector
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import org.junit.Assert.assertSame
import org.junit.Test

class DefaultBoardScannerTest {

    @Test
    fun scan_whenCornersNotFound_returnsOriginalImage() {
        val image = RawRgbImage(ByteArray(2 * 2 * 3), width = 2, height = 2)
        val detector = NullCornerDetector()
        val scanner = DefaultBoardScanner(detector)

        val result = scanner.scan(image)

        assertSame(image, result)
    }

    private class NullCornerDetector : BoardCornerDetector {

        override fun getCorners(image: RawRgbImage) = null
    }
}
