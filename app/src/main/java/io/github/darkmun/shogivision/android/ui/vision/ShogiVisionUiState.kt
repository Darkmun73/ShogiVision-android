package io.github.darkmun.shogivision.android.ui.vision

import android.net.Uri
import io.github.darkmun.shogivision.android.domain.model.Board

data class ShogiVisionUiState(
    val selectedImage: Uri? = null,
    val board: Board? = null
)