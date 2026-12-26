package io.github.darkmun.shogivision.android.data.opencv

import org.junit.Assert
import org.junit.BeforeClass
import org.opencv.android.OpenCVLoader

abstract class OpenCvTest {

    companion object {
        @JvmStatic
        @BeforeClass
        fun loadOpenCv() {
            Assert.assertTrue("OpenCV initialization failed!", OpenCVLoader.initLocal())
        }
    }
}