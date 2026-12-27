package io.github.darkmun.shogivision.android.data

import io.github.darkmun.shogivision.android.data.cornerdetector.BoardCornerDetector
import io.github.darkmun.shogivision.android.domain.model.Board
import io.github.darkmun.shogivision.android.domain.BoardScanner
import io.github.darkmun.shogivision.android.domain.Result
import io.github.darkmun.shogivision.android.domain.failure.ScanFailure
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import org.opencv.core.CvException

class DefaultBoardScanner(
    private val cornerDetector: BoardCornerDetector
) : BoardScanner {
    private val perspectiveWarper = PerspectiveWarper()

    override fun scan(image: RawRgbImage): Result<RawRgbImage, ScanFailure> {
        try {
            val corners = cornerDetector.getCorners(image)
                ?: return Result.Failure(ScanFailure.BoardNotFound)
            val warped = perspectiveWarper.warpPerspective(corners, image)
            return Result.Success(warped)
        } catch (e: CvException) {
            return Result.Failure(ScanFailure.Internal(e.message))
        }
    }
}