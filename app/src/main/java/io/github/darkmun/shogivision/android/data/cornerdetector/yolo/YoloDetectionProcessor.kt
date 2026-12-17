package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import io.github.darkmun.shogivision.android.data.model.Point2D
import kotlin.math.max
import kotlin.math.min

internal class YoloDetectionProcessor(
    private val candidateCount: Int,
    private val classCount: Int,
    private val maskCount: Int
) {
    private val outputSize = (4 + classCount + maskCount) * candidateCount
    fun processDetections(boxOutput: FloatArray, confidenceThreshold: Float, imageWidth: Int, imageHeight: Int): List<Detection> {
        require(boxOutput.size == outputSize) { "Unexpected YOLO detection output size" }
        val detections = ArrayList<Detection>()
        for (i in 0 until candidateCount) {
            var best = 0f
            var classId = 0
            for (c in 0 until classCount) {
                val score = boxOutput[(4 + c) * candidateCount + i]
                if (score > best) { best = score; classId = c }
            }
            if (best < confidenceThreshold) continue
            val box = extractBoxFromCandidate(
                boxOutput,
                candidateIndex = i,
                imageWidth, imageHeight
            )
            detections += Detection(
                box = box,
                score = best,
                maskCoefficients = FloatArray(maskCount) { prototypeIndex ->
                    boxOutput[(4 + classCount + prototypeIndex) * candidateCount + i]
                },
                classId = classId
            )
        }
        return detections
    }

    private fun extractBoxFromCandidate(
        boxOutput: FloatArray,
        candidateIndex: Int,
        imageWidth: Int, imageHeight: Int
    ): Box {
        val cx = boxOutput[candidateIndex] * imageWidth
        val cy = boxOutput[candidateCount + candidateIndex] * imageHeight
        val w = boxOutput[2 * candidateCount + candidateIndex] * imageWidth
        val h = boxOutput[3 * candidateCount + candidateIndex] * imageHeight
        val x1 = max(0f, cx - w / 2)
        val y1 = max(0f, cy - h / 2)
        val x2 = min(imageWidth.toFloat(), cx + w / 2)
        val y2 = min(imageHeight.toFloat(), cy + h / 2)
        val firstCorner = Point2D(x1, y1)
        val secondCorner = Point2D(x2, y2)
        return Box(firstCorner, secondCorner)
    }

    fun applyNms(items: List<Detection>, iouThreshold: Float): List<Detection> {
        val kept = mutableListOf<Detection>()
        items
            .sortedByDescending { it.score }
            .forEach { candidate ->
                val toKeepCandidate: Boolean = kept.none { keptDetection ->
                    val isSameClass = keptDetection.classId == candidate.classId
                    val aboveIouThreshold = iou(keptDetection.box, candidate.box) > iouThreshold
                    isSameClass && aboveIouThreshold
                }
                if (toKeepCandidate)
                    kept += candidate
            }
        return kept
    }

    private fun iou(a: Box, b: Box): Float {
        val intersectionLeft = max(a.firstCorner.x, b.firstCorner.x)
        val intersectionTop = max(a.firstCorner.y, b.firstCorner.y)
        val intersectionRight = min(a.secondCorner.x, b.secondCorner.x)
        val intersectionBottom = min(a.secondCorner.y, b.secondCorner.y)

        val intersectionWidth = max(0f, intersectionRight - intersectionLeft)
        val intersectionHeight = max(0f, intersectionBottom - intersectionTop)
        val intersectionArea = intersectionWidth * intersectionHeight

        val areaA = (a.secondCorner.x - a.firstCorner.x) * (a.secondCorner.y - a.firstCorner.y)
        val areaB = (b.secondCorner.x - b.firstCorner.x) * (b.secondCorner.y - b.firstCorner.y)
        val unionArea = areaA + areaB - intersectionArea

        return if (unionArea > 0f) intersectionArea / unionArea else 0f
    }
}