package com.cora.challenge.exception

import java.time.Instant

data class ApiErrorResponse(
    val errorType: ErrorType,
    val message: String,
    val timestamp: Instant = Instant.now()
)
