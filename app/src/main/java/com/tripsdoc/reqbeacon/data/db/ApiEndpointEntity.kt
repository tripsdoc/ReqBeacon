package com.tripsdoc.reqbeacon.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "api_endpoint")
data class ApiEndpointEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val url: String,
    // GET, POST, PUT, DELETE, PATCH, HEAD
    val method: String = "GET",

    // Example:
    // {"Authorization":"Bearer token","Accept":"application/json"}
    val headersJson: String? = null,

    // For POST/PUT/PATCH
    val bodyJson: String? = null,

    val isActive: Boolean = true,

    val lastStatus: String? = null,
    val lastStatusCode: Int? = null,
    val lastResponseTimeMs: Long? = null,
    val lastCheckedAt: Long? = null,
    val lastErrorMessage: String? = null
)