package io.github.darkmun.shogivision.android.data.cornerdetector.yolo

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel
import io.github.darkmun.shogivision.android.data.FileNames
import io.github.darkmun.shogivision.android.data.opencv.ReadMode
import io.github.darkmun.shogivision.android.data.opencv.decodeImage
import io.github.darkmun.shogivision.android.data.opencv.use
import io.github.darkmun.shogivision.android.data.readBytes
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import org.opencv.android.OpenCVLoader
import org.opencv.core.Core
import org.opencv.core.Mat

@RunWith(AndroidJUnit4::class)
class YoloV8LiteRtSingleSegTest {
    private val testAssetManager = InstrumentationRegistry.getInstrumentation().context.assets
    private lateinit var compiledModel: CompiledModel
    private lateinit var segmenter: YoloV8LiteRtSingleSeg

    @Before
    fun setUp() {
        val assetManager = ApplicationProvider.getApplicationContext<Context>().assets
        compiledModel = CompiledModel.create(assetManager, FileNames.BOARD_SEGMENTER_MODEL, CompiledModel.Options(Accelerator.CPU))
        segmenter = YoloV8LiteRtSingleSeg(compiledModel)
    }

    @After
    fun tearDown() {
        compiledModel.close()
        segmenter.close()
    }

    @Test
    fun segment_boardOnImage_maskMatchesWithReferenceOn97PercentOrMore() {
        val imageByteArray = testAssetManager.readBytes(FileNames.SHOGIBOARD)
        val maskReferenceByteArray = testAssetManager.readBytes(FileNames.SHOGIBOARD_MASK_REFERENCE)
        val maskReference = decodeImage(maskReferenceByteArray, ReadMode.Grayscale)

        val mask = decodeImage(imageByteArray, ReadMode.Color).use { decoded ->
            segmenter.segment(decoded)
        }

        Assert.assertNotNull("There is no board on image", mask); mask!!
        val iou = try {
            masksIou(mask, maskReference)
        } finally {
            mask.release()
            maskReference.release()
        }
        Assert.assertTrue(iou > 0.97)
    }

    @Test
    fun segment_boardPartOnImage_maskMatchesWithReferenceOn97PercentOrMore() {
        val imageByteArray = testAssetManager.readBytes(FileNames.SHOGIBOARD_PART)
        val maskReferenceByteArray = testAssetManager.readBytes(FileNames.SHOGIBOARD_PART_MASK_REFERENCE)
        val maskReference = decodeImage(maskReferenceByteArray, ReadMode.Grayscale)

        val mask = decodeImage(imageByteArray, ReadMode.Color).use { decoded ->
            segmenter.segment(decoded)
        }

        Assert.assertNotNull("There is no board on image", mask); mask!!
        val iou = try {
            masksIou(mask, maskReference)
        } finally {
            mask.release()
            maskReference.release()
        }

        Assert.assertTrue(iou > 0.97)
    }

    @Test
    fun segment_noBoardOnImage_maskIsNull() {
        val imageByteArray = testAssetManager.readBytes(FileNames.NOBOARD)

        val mask = decodeImage(imageByteArray, ReadMode.Color).use { decoded ->
            segmenter.segment(decoded)
        }

        Assert.assertNull(mask)
    }

    private fun masksIou(mask1: Mat, mask2: Mat): Double {
        val intersectionMat = Mat()
        val unionMat = Mat()

        try {
            Core.bitwise_and(mask1, mask2, intersectionMat)
            Core.bitwise_or(mask1, mask2, unionMat)

            val intersection = Core.countNonZero(intersectionMat).toDouble()
            val union = Core.countNonZero(unionMat).toDouble()

            return if (union > 0.0) intersection / union else 1.0
        } finally {
            intersectionMat.release()
            unionMat.release()
        }
    }

    companion object {
        @JvmStatic
        @BeforeClass
        fun loadOpenCv() {
            Assert.assertTrue("OpenCV initialization failed!", OpenCVLoader.initLocal())
        }
    }
}