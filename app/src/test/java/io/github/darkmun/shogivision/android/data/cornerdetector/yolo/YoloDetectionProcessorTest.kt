package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import io.github.darkmun.shogivision.android.data.model.Point2D
import org.junit.Assert
import org.junit.Test

class YoloDetectionProcessorTest {
    private val delta = 1e-6f
    @Test
    fun processDetections_outputSizeDoesNotMatch_throwsIllegalArgumentException() {
        val processor = YoloDetectionProcessor(2, 2, 1)

        Assert.assertThrows(IllegalArgumentException::class.java) {
            processor.processDetections(FloatArray(13), 0.5f, 100, 100)
        }
    }

    @Test
    fun processDetections_scoresMeetThreshold_returnsScaledBoxesAndMasks() {
        val processor = YoloDetectionProcessor(2, 2, 2)
        val output = floatArrayOf(
            0.5f, 0.25f,    // normalized center x
            0.5f, 0.5f,     // normalized center y
            0.2f, 0.1f,    // normalized width
            0.4f, 0.2f,     // normalized height
            0.2f, 0.7f,     // class 0
            0.8f, 0.4f,     // class 1
            1f, 3f,         // mask coefficient 0
            2f, 4f          // mask coefficient 1
        )
        val expectedDetections = arrayOf(
            Detection(
                box = Box(Point2D(80f, 30f), Point2D(120f, 70f)),
                score = 0.8f,
                classId = 1,
                maskCoefficients = floatArrayOf(1f, 2f)
            ),
            Detection(
                box = Box(Point2D(40f, 40f), Point2D(60f, 60f)),
                score = 0.7f,
                classId = 0,
                maskCoefficients = floatArrayOf(3f, 4f)
            )
        )

        val resultDetections = processor.processDetections(output, 0.5f, 200, 100)

        Assert.assertEquals(2, resultDetections.size)
        Assert.assertEquals(expectedDetections[0], resultDetections[0])
        Assert.assertEquals(expectedDetections[1], resultDetections[1])
    }

    @Test
    fun processDetections_scoreBelowThreshold_isExcluded() {
        val processor = YoloDetectionProcessor(1, 2, 0)
        val output = floatArrayOf(50f, 50f, 10f, 10f, 0.49f, 0.2f)

        val detections = processor.processDetections(output, 0.5f, 100, 100)

        Assert.assertTrue(detections.isEmpty())
    }

    @Test
    fun processDetections_scoreEqualsThreshold_isIncluded() {
        val processor = YoloDetectionProcessor(1, 1, 0)
        val output = floatArrayOf(0.5f, 0.5f, 0.1f, 0.1f, 0.5f)
        val expectedDetection = defaultDetection(Box(Point2D(45f, 45f), Point2D(55f, 55f)), 0.5f, 0)

        val resultDetections = processor.processDetections(output, 0.5f, 100, 100)

        Assert.assertEquals(listOf(expectedDetection), resultDetections)
    }

    @Test
    fun processDetections_boxExtendsOutsideImage_clampsToImageBounds() {
        val processor = YoloDetectionProcessor(1, 1, 0)
        val output = floatArrayOf(0f, 1f, 0.4f, 0.4f, 0.9f)
        val expectedBox = Box(Point2D(0f, 80f), Point2D(20f, 100f))

        val detection = processor.processDetections(output, 0.5f, 100, 100).single()

        Assert.assertEquals(expectedBox, detection.box)
    }

    @Test
    fun applyNms_heavilyOverlappingBoxesOfSameClass_keepsHighestScore() {
        val processor = YoloDetectionProcessor(1, 1, 0)
        val low = defaultDetection(Box(Point2D(0f, 0f), Point2D(10f, 10f)), 0.7f, 0)
        val high = defaultDetection(Box(Point2D(1f, 1f), Point2D(11f, 11f)), 0.9f, 0)
        val expectedDetections = listOf(high)

        val resultDetections = processor.applyNms(listOf(low, high), 0.5f)

        Assert.assertEquals(expectedDetections, resultDetections)
    }

    @Test
    fun applyNms_heavilyOverlappingBoxesOfDifferentClasses_keepsBoth() {
        val processor = YoloDetectionProcessor(1, 1, 0)
        val first = defaultDetection(Box(Point2D(0f, 0f), Point2D(10f, 10f)), 0.7f, 0)
        val second = defaultDetection(Box(Point2D(1f, 1f), Point2D(11f, 11f)), 0.9f, 1)
        val expectedDetections = listOf(second, first)

        val resultDetections = processor.applyNms(listOf(first, second), 0.5f)

        Assert.assertEquals(expectedDetections, resultDetections)
    }

    @Test
    fun applyNms_nonOverlappingBoxesOfSameClass_keepsBoth() {
        val processor = YoloDetectionProcessor(1, 1, 0)
        val first = defaultDetection(Box(Point2D(0f, 0f), Point2D(10f, 10f)), 0.7f, 0)
        val second = defaultDetection(Box(Point2D(20f, 20f), Point2D(30f, 30f)), 0.9f, 0)
        val expectedDetections = listOf(second, first)

        val resultDetections = processor.applyNms(listOf(first, second), 0.5f)

        Assert.assertEquals(expectedDetections, resultDetections)
    }

    @Test
    fun applyNms_iouEqualsThreshold_keepsBothBoxes() {
        val processor = YoloDetectionProcessor(1, 1, 0)
        val first = defaultDetection(Box(Point2D(0f, 0f), Point2D(10f, 10f)), 0.9f, 0)
        val second = defaultDetection(Box(Point2D(0f, 0f), Point2D(5f, 10f)), 0.8f, 0)
        val expectedDetections = listOf(first, second)

        val resultDetections = processor.applyNms(listOf(first, second), 0.5f)

        Assert.assertEquals(expectedDetections, resultDetections)
    }

    @Test
    fun applyNms_emptyList_returnsEmptyList() {
        val processor = YoloDetectionProcessor(1, 1, 0)
        val expectedDetections = emptyList<Detection>()

        val resultDetections = processor.applyNms(emptyList(), 0.5f)

        Assert.assertEquals(expectedDetections, resultDetections)
    }

    @Test
    fun applyNms_singleDetection_returnsSameDetection() {
        val processor = YoloDetectionProcessor(1, 1, 0)
        val onlyDetection = defaultDetection(Box(Point2D(0f, 0f), Point2D(10f, 10f)), 0.9f, 0)
        val expectedDetections = listOf(onlyDetection)

        val resultDetections = processor.applyNms(listOf(onlyDetection), 0.5f)

        Assert.assertEquals(expectedDetections, resultDetections)
    }

    private fun defaultDetection(box: Box, score: Float, classId: Int) =
        Detection(box, score, classId, FloatArray(0))
}
