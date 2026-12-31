package io.github.darkmun.shogivision.android.domain.failure

sealed interface ImageLoadFailure: AppFailure {
    data object SourceNotFound: ImageLoadFailure
    data class DecodeFailed(val message: String? = null): ImageLoadFailure
}