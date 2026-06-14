package com.tripsdoc.reqbeacon.repository

import com.tripsdoc.reqbeacon.data.db.ApiCheckHistoryEntity
import com.tripsdoc.reqbeacon.data.db.ApiDao
import com.tripsdoc.reqbeacon.data.db.ApiEndpointEntity
import com.tripsdoc.reqbeacon.network.ApiStatusChecker
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class ApiRepository(
    private val dao: ApiDao,
    private val checker: ApiStatusChecker = ApiStatusChecker()
) {
    fun observerAllApis() = dao.observeAllApis()

    suspend fun insertApi(api: ApiEndpointEntity): Long {
        return dao.insertApi(api)
    }

    suspend fun updateApi(api: ApiEndpointEntity) {
        dao.updateApi(api)
    }

    suspend fun getApiById(apiId: Int): ApiEndpointEntity? {
        return dao.getApiById(apiId)
    }

    suspend fun getLatestHistory(): List<ApiCheckHistoryEntity> {
        return dao.getLatestHistory()
    }

    suspend fun deleteApi(api: ApiEndpointEntity) {
        dao.deleteHistoryForApi(api.id.toLong())
        dao.deleteApiById(api.id)
    }

    suspend fun checkAllApis(
        maxConcurrent: Int = 5
    ) {
        val activeApis = dao.getActiveApis()

        if (activeApis.isEmpty()) return

        val semaphore = Semaphore(maxConcurrent)

        coroutineScope {
            activeApis.map { api ->
                async {
                    semaphore.withPermit {
                        checkSingelApi(api)
                    }
                }
            }
        }

        deleteVeryOldHistory()
    }

    suspend fun checkSingelApi(api: ApiEndpointEntity) {
        val result = checker.check(api)
        val checkedAt = System.currentTimeMillis()

        dao.insertHistory(
            ApiCheckHistoryEntity(
                apiId = api.id.toLong(),
                apiName = api.name,
                status = result.status,
                statusCode = result.statusCode,
                responseTimeMs = result.responseTimeMs,
                errorMessage = result.errorMessage,
                checkedAt = checkedAt
            )
        )

        dao.updateLatestStatus(
            apiId = api.id.toLong(),
            status = result.status,
            statusCode = result.statusCode,
            responseTimeMs = result.responseTimeMs,
            checkedAt = checkedAt,
            errorMessage = result.errorMessage
        )
    }

    private suspend fun deleteVeryOldHistory() {
        val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24L * 60L * 60L * 1000L)
        dao.deleteOldHistory(thirtyDaysAgo)
    }
}
