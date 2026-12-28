package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import com.google.ai.edge.litert.CompiledModel
import com.google.ai.edge.litert.TensorBuffer
import org.opencv.core.Mat


/** Runs YOLOv8-seg inference and returns the highest-confidence instance mask.
 *
 * Model must have one input with name "args_0" and two outputs with names: "output_0", "output_1"
 * */
class YoloV8LiteRtSingleSeg(
    private val model: CompiledModel,
    private val confidenceThreshold: Float = 0.7f,
    private val iouThreshold: Float = 0.5f,
) : AutoCloseable {
    private val inputShape: List<Int> = model.getInputTensorType("args_0").layout?.dimensions
        ?: error("Model input 'args_0' has no shape information")
    private val detectionShape: List<Int> = model.getOutputTensorType("output_0").layout?.dimensions
        ?: error("Model output 'output_0' has no shape information")
    private val prototypeShape: List<Int> = model.getOutputTensorType("output_1").layout?.dimensions
        ?: error("Model output 'output_1' has no shape information")
    private val inputs: List<TensorBuffer> = model.createInputBuffers()
    private val outputs: List<TensorBuffer> = model.createOutputBuffers()

    init {
        require(inputShape.size == 4 && inputShape[0] == 1 && inputShape[1] == 3) {
            "Expected NCHW [1, 3, height, width] RGB input, got $inputShape"
        }
        require(detectionShape.size == 3 && detectionShape[0] == 1)
        require(prototypeShape.size == 4 && prototypeShape[0] == 1)
        require(inputs.size == 1 && outputs.size >= 2)
    }

    private val inputHeight: Int = inputShape[2]
    private val inputWidth: Int = inputShape[3]
    private val candidateCount: Int = detectionShape[2]
    private val maskCount: Int = prototypeShape[1]
    private val classCount: Int = detectionShape[1] - 4 - maskCount
    private val maskHeight: Int = prototypeShape[2]
    private val maskWidth: Int = prototypeShape[3]

    init {
        require(candidateCount > 0 && classCount > 0 && maskCount > 0)
    }

    private val imagePreprocessor = YoloImagePreprocessor(inputWidth, inputHeight)
    private val detectionProcessor = YoloDetectionProcessor(candidateCount, classCount, maskCount)
    private val maskDecoder = YoloMaskDecoder(maskCount, maskWidth, maskHeight)

    @Volatile
    private var isClosed = false

    fun segment(image: Mat): Mat? {
        val input = imagePreprocessor.prepareInput(image)
        val (boxOutput, prototypeOutput) = runInference(input)
        val candidates = detectionProcessor.processDetections(
            boxOutput,
            confidenceThreshold,
            imageWidth = image.cols(),
            imageHeight = image.rows()
        )
        val selected = detectionProcessor.applyNms(candidates, iouThreshold).firstOrNull()
            ?: return null
        return maskDecoder.createMask(
            detection = selected,
            prototypeOutput,
            imageWidth = image.cols(),
            imageHeight = image.rows()
        )
    }

    @Synchronized
    private fun runInference(input: FloatArray): Pair<FloatArray, FloatArray> {
        inputs[0].writeFloat(input)
        model.run(inputs, outputs)
        return outputs[0].readFloat() to outputs[1].readFloat()
    }

    @Synchronized
    override fun close() {
        if (isClosed) return
        isClosed = true

        inputs.forEach(TensorBuffer::close)
        outputs.forEach(TensorBuffer::close)
    }
}
