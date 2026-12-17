package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import io.github.darkmun.shogivision.android.data.opencv.use
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import kotlin.math.ceil
import kotlin.math.exp

internal class YoloMaskDecoder(
    private val maskCount: Int,
    private val maskWidth: Int,
    private val maskHeight: Int
) {
    fun createMask(
        detection: Detection,
        prototypeOutput: FloatArray,
        imageWidth: Int,
        imageHeight: Int,
    ): Mat? {
        require(prototypeOutput.size == maskCount * maskHeight * maskWidth) { "Unexpected YOLO prototype output size" }
        val maskProbabilities = combineMaskPrototypes(detection, prototypeOutput)
        val fullResolutionMask = resizeMask(maskProbabilities, imageWidth, imageHeight)
        val binaryMask = Mat()
        try {
            Imgproc.threshold(fullResolutionMask, binaryMask, 0.5, 255.0, Imgproc.THRESH_BINARY)
            binaryMask.convertTo(binaryMask, CvType.CV_8UC1)
            return cropMaskToBox(binaryMask, detection.box, imageWidth, imageHeight)
        } finally {
            maskProbabilities.release()
            fullResolutionMask.release()
            binaryMask.release()
        }
    }

    private fun combineMaskPrototypes(
        detection: Detection,
        prototypeOutput: FloatArray,
    ): Mat {
        val probabilities = FloatArray(maskHeight * maskWidth)
        for (pixelIndex in probabilities.indices) {
            var logit = 0f
            for (prototypeIndex in 0 until maskCount) {
                val prototypePixelIndex = prototypeIndex * maskHeight * maskWidth + pixelIndex
                logit += detection.maskCoefficients[prototypeIndex] * prototypeOutput[prototypePixelIndex]
            }
            probabilities[pixelIndex] = sigmoid(logit)
        }

        return Mat(maskHeight, maskWidth, CvType.CV_32FC1).also {
            it.put(0, 0, probabilities)
        }
    }

    private fun resizeMask(mask: Mat, imageWidth: Int, imageHeight: Int): Mat = Mat().also {
        Imgproc.resize(
            mask,
            it,
            Size(imageWidth.toDouble(), imageHeight.toDouble())
        )
    }

    private fun resizeAndBlurMask(mask: Mat, imageWidth: Int, imageHeight: Int): Mat = Mat().also {
        Mat().use { temp ->
            Imgproc.resize(
                mask,
                temp,
                Size(imageWidth.toDouble(), imageHeight.toDouble()),
                0.0,
                0.0,
                Imgproc.INTER_CUBIC
            )
            val blurSize = Size(imageWidth.toDouble() / maskWidth, imageHeight.toDouble() / maskHeight)
            Imgproc.blur(temp, it, blurSize)
        }
    }

    private fun cropMaskToBox(mask: Mat, box: Box, imageWidth: Int, imageHeight: Int): Mat? {
        val x1 = ceil(box.firstCorner.x).toInt().coerceIn(0, imageWidth)
        val y1 = ceil(box.firstCorner.y).toInt().coerceIn(0, imageHeight)
        val x2 = ceil(box.secondCorner.x).toInt().coerceIn(0, imageWidth)
        val y2 = ceil(box.secondCorner.y).toInt().coerceIn(0, imageHeight)
        if (x2 <= x1 || y2 <= y1) return null

        val result = Mat.zeros(imageHeight, imageWidth, CvType.CV_8UC1)
        val sourceRoi = mask.submat(y1, y2, x1, x2)
        val resultRoi = result.submat(y1, y2, x1, x2)
        try {
            sourceRoi.copyTo(resultRoi)
            return result
        } catch (exception: Exception) {
            result.release()
            throw exception
        } finally {
            sourceRoi.release()
            resultRoi.release()
        }
    }
}

private fun sigmoid(value: Float): Float =
    if (value >= 0f) 1f / (1f + exp(-value)) else exp(value) / (1f + exp(value))