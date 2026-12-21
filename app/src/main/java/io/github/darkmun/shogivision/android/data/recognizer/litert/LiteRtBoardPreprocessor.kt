package io.github.darkmun.shogivision.android.data.recognizer.litert

import io.github.darkmun.shogivision.android.data.opencv.toMat
import io.github.darkmun.shogivision.android.data.opencv.use
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

class LiteRtBoardPreprocessor(
    private val tileTargetWidth: Int,
    private val tileTargetHeight: Int,
    private val gridWidth: Int,
    private val gridHeight: Int
) {
    private val boardTargetWidth = tileTargetWidth * gridWidth
    private val boardTargetHeight = tileTargetHeight * gridHeight

    fun prepareInput(boardImage: RawRgbImage): FloatArray {
        val flatImageBuffer = FloatArray(boardTargetWidth * boardTargetHeight)
        resizeToTarget(boardImage).use { resized ->
            toGrayscale(resized).use { grayscale ->
                Mat().use { grayscaleFloatMat ->
                    grayscale.convertTo(grayscaleFloatMat, CvType.CV_32F, 1.0/255.0)
                    grayscaleFloatMat.get(0,0, flatImageBuffer)
                }
            }
        }

        return writeTilesFrom(flatImageBuffer)
    }

    private fun resizeToTarget(boardImage: RawRgbImage): Mat {
        val boardMat = boardImage.toMat()

        if (boardMat.cols() == boardTargetWidth && boardMat.rows() == boardTargetHeight)
            return boardMat
        else {
            val resized = Mat()
            boardMat.use {
                Imgproc.resize(
                    boardMat,
                    resized,
                    Size(boardTargetWidth.toDouble(), boardTargetHeight.toDouble()),
                    0.0,
                    0.0,
                    Imgproc.INTER_AREA
                )
            }
            return resized
        }
    }

    private fun toGrayscale(mat: Mat): Mat =
        Mat().apply {
            Imgproc.cvtColor(mat, this, Imgproc.COLOR_BGR2GRAY)
        }

    private fun writeTilesFrom(flatImage: FloatArray): FloatArray {
        val result = FloatArray(boardTargetWidth * boardTargetHeight)
        var dstOffset = 0
        for (gridY in 0 until gridHeight) {
            val baseRow = gridY * tileTargetHeight
            for (gridX in 0 until gridWidth) {
                val baseCol = gridX * tileTargetWidth

                for (row in 0 until tileTargetHeight) {
                    val srcOffset = (baseRow + row) * boardTargetWidth + baseCol
                    flatImage.copyInto(
                        destination = result,
                        destinationOffset = dstOffset,
                        startIndex = srcOffset,
                        endIndex = srcOffset + tileTargetWidth
                    )
                    dstOffset += tileTargetWidth
                }
            }
        }
        return result
    }
}