package io.github.darkmun.shogivision.android.domain.failure

sealed interface ScanFailure: AppFailure {
    data object BoardNotFound: ScanFailure
    data class Internal(val message: String? = null): ScanFailure
}