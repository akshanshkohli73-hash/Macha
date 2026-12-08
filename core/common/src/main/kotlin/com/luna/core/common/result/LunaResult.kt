package com.luna.core.common.result

/**
 * A covariant result wrapper used across the domain/data layers so failures are explicit and
 * never thrown across module boundaries.
 */
sealed interface LunaResult<out T> {
    data class Success<T>(val value: T) : LunaResult<T>
    data class Failure(val error: LunaError) : LunaResult<Nothing>

    companion object {
        fun <T> success(value: T): LunaResult<T> = Success(value)
        fun failure(error: LunaError): LunaResult<Nothing> = Failure(error)
    }
}

fun <T> LunaResult<T>.getOrNull(): T? = if (this is LunaResult.Success) value else null

fun <T, R> LunaResult<T>.map(transform: (T) -> R): LunaResult<R> =
    when (this) {
        is LunaResult.Success -> LunaResult.success(transform(value))
        is LunaResult.Failure -> this
    }

inline fun <T> LunaResult<T>.onFailure(action: (LunaError) -> Unit): LunaResult<T> {
    if (this is LunaResult.Failure) action(error)
    return this
}

inline fun <T> LunaResult<T>.onSuccess(action: (T) -> Unit): LunaResult<T> {
    if (this is LunaResult.Success) action(value)
    return this
}

/** Standardized error taxonomy shared by every source/repository. */
sealed class LunaError(open val message: String) {
    data class Network(override val message: String) : LunaError(message)
    data class NotFound(override val message: String) : LunaError(message)
    data class AuthRequired(override val message: String) : LunaError(message)
    data class Unsupported(override val message: String) : LunaError(message)
    data class Cache(override val message: String) : LunaError(message)
    data class Unknown(override val message: String) : LunaError(message)
}
