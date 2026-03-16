package com.cora.challenge.exception

class ApiException(
    val errorType: ErrorType,
    override val message: String
) : RuntimeException(message)
