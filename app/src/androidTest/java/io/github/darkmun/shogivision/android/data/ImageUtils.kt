package io.github.darkmun.shogivision.android.data

import io.github.darkmun.shogivision.android.data.opencv.ReadMode
import io.github.darkmun.shogivision.android.data.opencv.decodeImage
import io.github.darkmun.shogivision.android.data.opencv.use
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Scalar
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

fun ByteArray.toRawRgbImage(): RawRgbImage =
    decodeImage(this, ReadMode.Color).use { bgr ->
        Mat().use { rgb ->
            Imgproc.cvtColor(bgr, rgb, Imgproc.COLOR_BGR2RGB)

            val size = rgb.rows() * rgb.cols() * 3
            val pixels = ByteArray(size)
            rgb.get(0, 0, pixels)
            RawRgbImage(
                pixels,
                width = rgb.cols(),
                height = rgb.rows()
            )
        }
    }

fun FloatArray.divBy(value: Float): FloatArray {
    for (i in indices) {
        this[i] /= value
    }
    return this
}

fun computeSlidingWindowSsim(i1: Mat, i2: Mat): Double {
    val c1 = 6.5025   // (0.01 * 255)^2
    val c2 = 58.5225  // (0.03 * 255)^2

    val d = CvType.CV_64F
    val mat1 = Mat(); val mat2 = Mat()
    i1.convertTo(mat1, d)
    i2.convertTo(mat2, d)

    val mat1Sq = Mat(); val mat2Sq = Mat(); val mat1Mat2 = Mat()
    Core.multiply(mat1, mat1, mat1Sq)
    Core.multiply(mat2, mat2, mat2Sq)
    Core.multiply(mat1, mat2, mat1Mat2)

    val mu1 = Mat(); val mu2 = Mat()
    val gaussSize = Size(11.0, 11.0)
    Imgproc.GaussianBlur(mat1, mu1, gaussSize, 1.5)
    Imgproc.GaussianBlur(mat2, mu2, gaussSize, 1.5)

    val mu1Sq = Mat(); val mu2Sq = Mat(); val mu1Mu2 = Mat()
    Core.multiply(mu1, mu1, mu1Sq)
    Core.multiply(mu2, mu2, mu2Sq)
    Core.multiply(mu1, mu2, mu1Mu2)

    val sigma1Sq = Mat(); val sigma2Sq = Mat(); val sigma12 = Mat()
    Imgproc.GaussianBlur(mat1Sq, sigma1Sq, gaussSize, 1.5)
    Core.subtract(sigma1Sq, mu1Sq, sigma1Sq)

    Imgproc.GaussianBlur(mat2Sq, sigma2Sq, gaussSize, 1.5)
    Core.subtract(sigma2Sq, mu2Sq, sigma2Sq)

    Imgproc.GaussianBlur(mat1Mat2, sigma12, gaussSize, 1.5)
    Core.subtract(sigma12, mu1Mu2, sigma12)

    val t1 = Mat(); val t2 = Mat(); val t3 = Mat()
    Core.multiply(mu1Mu2, Scalar.all(2.0), t1)
    Core.add(t1, Scalar.all(c1), t1)

    Core.multiply(sigma12, Scalar.all(2.0), t2)
    Core.add(t2, Scalar.all(c2), t2)

    Core.multiply(t1, t2, t3) // t3 = числитель

    Core.add(mu1Sq, mu2Sq, t1)
    Core.add(t1, Scalar.all(c1), t1)

    Core.add(sigma1Sq, sigma2Sq, t2)
    Core.add(t2, Scalar.all(c2), t2)

    val denominator = Mat()
    Core.multiply(t1, t2, denominator)

    val ssimMap = Mat()
    Core.divide(t3, denominator, ssimMap)

    val meanScalar = Core.mean(ssimMap)
    val channels = i1.channels()
    var avgSsim = 0.0
    for (c in 0 until channels) {
        avgSsim += meanScalar.`val`[c]
    }
    avgSsim /= channels

    listOf(
        mat1, mat2, mat1Sq, mat2Sq, mat1Mat2,
        mu1, mu2, mu1Sq, mu2Sq, mu1Mu2,
        sigma1Sq, sigma2Sq, sigma12,
        t1, t2, t3, denominator, ssimMap
    ).forEach { it.release() }

    return avgSsim
}