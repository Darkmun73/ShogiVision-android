package io.github.darkmun.shogivision.android.data

import io.github.darkmun.shogivision.android.data.cornerdetector.BoardCornerDetector
import io.github.darkmun.shogivision.android.domain.model.Board
import io.github.darkmun.shogivision.android.domain.BoardScanner
import io.github.darkmun.shogivision.android.domain.model.RawRgbImage

class DefaultBoardScanner(
    private val cornerDetector: BoardCornerDetector
) : BoardScanner {
    private val perspectiveWarper = PerspectiveWarper()

    override fun scan(image: RawRgbImage): RawRgbImage {
        val corners = cornerDetector.getCorners(image) ?: return image
        return perspectiveWarper.warpPerspective(corners, image)
    }
}