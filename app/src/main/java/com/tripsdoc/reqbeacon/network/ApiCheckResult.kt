package com.tripsdoc.reqbeacon.network

data class ApiCheckResult(
    val status: String,
    val statusCode: Int?,
    val responseTimeMs: Long?,
    val errorMessage: String?
)