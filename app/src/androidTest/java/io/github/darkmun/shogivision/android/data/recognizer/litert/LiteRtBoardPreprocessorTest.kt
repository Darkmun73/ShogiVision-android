package io.github.darkmun.shogivision.android.data.recognizer.litert

import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.darkmun.shogivision.android.data.divBy
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import org.junit.Assert
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import org.opencv.android.OpenCVLoader
import kotlin.math.abs

@RunWith(AndroidJUnit4::class)
class LiteRtBoardPreprocessorTest {
    private val delta = 1e-4f

    @Test
    fun prepareInput_multipleTiles_returnsGrayscalePixelsInTileMajorOrder() {
        val image = createTiledImage(
            tileValues = arrayOf(
                intArrayOf(20, 220),
                intArrayOf(220, 20)
            ),
            tileWidth = 8,
            tileHeight = 8
        )
        val preprocessor = LiteRtBoardPreprocessor(
            tileTargetWidth = 2,
            tileTargetHeight = 2,
            gridWidth = 2,
            gridHeight = 2
        )
        val expected = floatArrayOf(
            20f, 20f, 20f, 20f,
            220f, 220f, 220f, 220f,
            220f, 220f, 220f, 220f,
            20f, 20f, 20f, 20f
        ).divBy(255f)

        val result = preprocessor.prepareInput(image)

        Assert.assertEquals(expected.size, result.size)
        Assert.assertArrayEquals(
            expected,
            result,
            delta
        )
    }

    @Test
    fun prepareInput_imageSizeDiffersFromTarget_resizesToGridDimensions() {
        val image = createTiledImage(
            tileValues = arrayOf(intArrayOf(20, 220)),
            tileWidth = 16,
            tileHeight = 12
        )
        val preprocessor = LiteRtBoardPreprocessor(3, 2, 2, 1)
        
        val result = preprocessor.prepareInput(image)

        Assert.assertEquals(12, result.size)
        Assert.assertTrue(result.all { it in (20f/255f - delta)..(220f/255f + delta) })
        Assert.assertTrue(result.any { it < 0.5f })
        Assert.assertTrue(result.any { it > 0.5f })
    }

    @Test
    fun prepareInput_imageSizeMatchesTarget_returnsExpectedOutputSize() {
        val image = createTiledImage(
            tileValues = arrayOf(
                intArrayOf(20, 220),
                intArrayOf(220, 20)
            ),
            tileWidth = 2,
            tileHeight = 2
        )
        val preprocessor = LiteRtBoardPreprocessor(2, 2, 2, 2)

        val result = preprocessor.prepareInput(image)

        Assert.assertEquals(2 * 2 * 2 * 2, result.size)
        Assert.assertTrue(result.all { abs(it - 20f/255f) < delta || abs(it - 220f/255f) < delta })
    }

    private fun createTiledImage(
        tileValues: Array<IntArray>,
        tileWidth: Int,
        tileHeight: Int
    ): RawRgbImage {
        val gridHeight = tileValues.size
        val gridWidth = tileValues[0].size
        val width = gridWidth * tileWidth
        val height = gridHeight * tileHeight
        val pixels = ByteArray(width * height * 3)
        for (y in 0 until height) {
            for (x in 0 until width) {
                val value = tileValues[y / tileHeight][x / tileWidth].toByte()
                val offset = (y * width + x) * 3
                pixels[offset] = value
                pixels[offset + 1] = value
                pixels[offset + 2] = value
            }
        }
        return RawRgbImage(pixels, width, height)
    }

    companion object {
        @JvmStatic
        @BeforeClass
        fun loadOpenCv() {
            Assert.assertTrue("OpenCV initialization failed!", OpenCVLoader.initLocal())
        }
    }
}
