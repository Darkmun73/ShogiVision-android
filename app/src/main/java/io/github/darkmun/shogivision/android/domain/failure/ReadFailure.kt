package io.github.darkmun.shogivision.android.domain.failure

sealed interface ReadFailure: AppFailure {
    data class Internal(val message: String? = null): ReadFailure
}