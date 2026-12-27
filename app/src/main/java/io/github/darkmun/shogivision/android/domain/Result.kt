package io.github.darkmun.shogivision.android.domain

import io.github.darkmun.shogivision.android.domain.failure.AppFailure

sealed interface Result<out D, out E : AppFailure> {
    data class Success<out D>(val data: D) : Result<D, Nothing>
    data class Failure<out E : AppFailure>(val failure: E) : Result<Nothing, E>
}

inline fun <D, F : AppFailure> Result<D, F>.onSuccess(
    action: (D) -> Unit
): Result<D, F> {
    if (this is Result.Success) action(data)
    return this
}

inline fun <D, F : AppFailure> Result<D, F>.onFailure(
    action: (F) -> Unit
): Result<D, F> {
    if (this is Result.Failure) action(failure)
    return this
}

inline fun <D, F : AppFailure, R> Result<D, F>.flatMap(
    transform: (D) -> Result<R, F>
): Result<R, F> = when (this) {
    is Result.Success -> transform(data)
    is Result.Failure -> this
}