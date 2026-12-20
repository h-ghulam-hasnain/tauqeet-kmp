package com.tauqeet.library

import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

/**
 * Error payload returned inside [TauqeetResult] when an operation fails.
 *
 * @property code    Machine-readable error code (e.g., `"INVALID_COORDINATES"`, `"INVALID_METHOD"`).
 * @property message Human-readable description of the error.
 */
@OptIn(ExperimentalJsExport::class)
@JsExport
public data class TauqeetErrorInfo(
    public val code: String,
    public val message: String
)

/**
 * Unified result envelope returned by all top-level `tauqeet-kmp` functions.
 *
 * @property ok    `true` if the operation succeeded, `false` if an error occurred.
 * @property value The result payload when `ok == true`, or `null` on error.
 * @property error The error details when `ok == false`, or `null` on success.
 */
@OptIn(ExperimentalJsExport::class)
@JsExport
public data class TauqeetResult<out T>(
    public val ok: Boolean,
    public val value: T? = null,
    public val error: TauqeetErrorInfo? = null
)

/** Returns `true` if this result represents a failure. */
public fun <T> TauqeetResult<T>.isError(): Boolean = !ok

/** Returns the value if `ok == true`, or `null` otherwise. */
public fun <T> TauqeetResult<T>.getOrNull(): T? = if (ok) value else null

/** Returns the error info if `ok == false`, or `null` otherwise. */
public fun <T> TauqeetResult<T>.errorOrNull(): TauqeetErrorInfo? = error
