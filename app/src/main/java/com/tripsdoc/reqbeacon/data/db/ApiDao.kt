package com.tripsdoc.reqbeacon.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ApiDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApi(api: ApiEndpointEntity): Long

    @Update
    suspend fun updateApi(api: ApiEndpointEntity)

    @Insert
    suspend fun insertHistory(history: ApiCheckHistoryEntity)

    @Query("""
        SELECT * FROM api_endpoint
        WHERE isActive = 1
        ORDER BY id DESC
    """)
    suspend fun getActiveApis(): List<ApiEndpointEntity>

    @Query("""
        SELECT * FROM api_endpoint
        ORDER BY id DESC
    """)
    fun observeAllApis(): Flow<List<ApiEndpointEntity>>

    @Query("""
        SELECT * FROM api_endpoint
        WHERE id = :apiId
        LIMIT 1
    """)
    suspend fun getApiById(apiId: Int): ApiEndpointEntity?

    @Query("""
        SELECT * FROM api_check_history
        WHERE status NOT IN ('UP', 'REDIRECT')
        GROUP BY apiId
        ORDER BY checkedAt DESC
        LIMIT 2
    """)
    suspend fun getLatestHistory(): List<ApiCheckHistoryEntity>

    @Query("""
        DELETE FROM api_check_history
        WHERE apiId = :apiId
    """)
    suspend fun deleteHistoryForApi(apiId: Long)

    @Query("""
        DELETE FROM api_endpoint
        WHERE id = :apiId
    """)
    suspend fun deleteApiById(apiId: Int)

    @Query("""
        UPDATE api_endpoint
        SET 
            lastStatus = :status,
            lastStatusCode = :statusCode,
            lastResponseTimeMs = :responseTimeMs,
            lastCheckedAt = :checkedAt,
            lastErrorMessage = :errorMessage
        WHERE id = :apiId
    """)
    suspend fun updateLatestStatus(
        apiId: Long,
        status: String,
        statusCode: Int?,
        responseTimeMs: Long?,
        checkedAt: Long,
        errorMessage: String?
    )

    @Query("""
        DELETE FROM api_check_history
        WHERE checkedAt < :beforeTimestamp
    """)
    suspend fun deleteOldHistory(beforeTimestamp: Long)
}
