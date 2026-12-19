package com.tauqeet.library.astronomy

internal open class SearchConvergenceError(message: String) : Exception(message)

internal open class InvalidArgumentError(message: String) : IllegalArgumentException(message)

internal open class OperationAbortedError(message: String = "Operation was aborted") : Exception(message)
