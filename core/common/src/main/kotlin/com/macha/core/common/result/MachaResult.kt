package com.macha.core.common.result

/**
 * A covariant result wrapper used across the domain/data layers so failures are explicit and
 * never thrown across module boundaries.
 */
sealed interface MachaResult<out T> {
    data class Success<T>(val value: T) : MachaResult<T>
    data class Failure(val error: MachaError) : MachaResult<Nothing>

    companion object {
        fun <T> success(value: T): MachaResult<T> = Success(value)
        fun failure(error: MachaError): MachaResult<Nothing> = Failure(error)
    }
}

fun <T> MachaResult<T>.getOrNull(): T? = if (this is MachaResult.Success) value else null

fun <T, R> MachaResult<T>.map(transform: (T) -> R): MachaResult<R> =
    when (this) {
        is MachaResult.Success -> MachaResult.success(transform(value))
        is MachaResult.Failure -> this
    }

inline fun <T> MachaResult<T>.onFailure(action: (MachaError) -> Unit): MachaResult<T> {
    if (this is MachaResult.Failure) action(error)
    return this
}

inline fun <T> MachaResult<T>.onSuccess(action: (T) -> Unit): MachaResult<T> {
    if (this is MachaResult.Success) action(value)
    return this
}

/** Standardized error taxonomy shared by every source/repository. */
sealed class MachaError(open val message: String) {
    data class Network(override val message: String) : MachaError(message)
    data class NotFound(override val message: String) : MachaError(message)
    data class AuthRequired(override val message: String) : MachaError(message)
    data class Unsupported(override val message: String) : MachaError(message)
    data class Cache(override val message: String) : MachaError(message)
    data class Unknown(override val message: String) : MachaError(message)
}
