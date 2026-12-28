package io.github.darkmun.shogivision.android.data

import io.github.darkmun.shogivision.android.data.cornerdetector.BoardCornerDetector
import io.github.darkmun.shogivision.android.domain.BoardScanner
import io.github.darkmun.shogivision.android.domain.Result
import io.github.darkmun.shogivision.android.domain.failure.ScanFailure
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage
import org.opencv.core.CvException
import javax.inject.Inject

class DefaultBoardScanner @Inject constructor(
    private val cornerDetector: BoardCornerDetector,
    private val perspectiveWarper: PerspectiveWarper = PerspectiveWarper()
) : BoardScanner {
    override suspend fun scan(image: RawRgbImage): Result<RawRgbImage, ScanFailure> {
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
