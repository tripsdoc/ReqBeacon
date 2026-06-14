package com.tripsdoc.reqbeacon.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "api_check_history")
data class ApiCheckHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val apiName: String,
    val apiId: Long,

    val status: String,
    val statusCode: Int?,
    val responseTimeMs: Long?,
    val errorMessage: String?,
    val checkedAt: Long
)