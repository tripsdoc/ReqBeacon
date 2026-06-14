package com.tripsdoc.reqbeacon.data.model

data class APIStatus(
    val id: Int,
    val name: String,
    val url: String,
    val method: String,
    val lastStatus: String,
    val lastCheckedAt: Long?,
    val lastResponse: Long?,
    val lastError: String?,
    val parameters: List<APIParameter>
)

data class APIParameter(
    val id: Int,
    val statusId: Int,
    val key: String,
    val value: String
)