package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import io.github.darkmun.shogivision.android.data.opencv.use
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

internal class YoloImagePreprocessor(
    private val inputWidth: Int,
    private val inputHeight: Int
) {
    private companion object {
        const val CHANNEL_COUNT = 3
        const val PIXEL_VALUE_SCALE = 255f
    }

    fun prepareInput(image: Mat): FloatArray {
        val result =
            Mat().use { rgbImage ->
                Imgproc.cvtColor(image, rgbImage, Imgproc.COLOR_BGR2RGB)
                Mat().use { resizedImage ->
                    Imgproc.resize(rgbImage, resizedImage, Size(inputWidth.toDouble(), inputHeight.toDouble()))
                    val rgbPixels = readRgbPixels(resizedImage)
                    convertRgbToNormalizedNchw(rgbPixels)
                }
            }
        return result
    }

    private fun readRgbPixels(image: Mat): ByteArray =
        ByteArray(inputWidth * inputHeight * CHANNEL_COUNT).also { pixels ->
            image.get(0, 0, pixels)
        }

    private fun convertRgbToNormalizedNchw(rgbPixels: ByteArray): FloatArray {
        val pixelsPerChannel = inputWidth * inputHeight
        val nchw = FloatArray(rgbPixels.size)

        for (pixelIndex in 0 until pixelsPerChannel) {
            val rgbIndex = pixelIndex * CHANNEL_COUNT
            nchw[pixelIndex] = normalizePixel(rgbPixels[rgbIndex])
            nchw[pixelsPerChannel + pixelIndex] = normalizePixel(rgbPixels[rgbIndex + 1])
            nchw[2 * pixelsPerChannel + pixelIndex] = normalizePixel(rgbPixels[rgbIndex + 2])
        }

        return nchw
    }

    private fun normalizePixel(pixel: Byte): Float =
        (pixel.toInt() and 0xff) / PIXEL_VALUE_SCALE
}