package com.tripsdoc.reqbeacon.network

import com.tripsdoc.reqbeacon.data.db.ApiEndpointEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

class ApiStatusChecker {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun check(api: ApiEndpointEntity): ApiCheckResult {
        return withContext(Dispatchers.IO) {
            val startTime = System.currentTimeMillis()

            try {
                val request = buildRequest(api)
                val response = client.newCall(request).execute()
                val elapsed = System.currentTimeMillis() - startTime

                response.use {
                    val code = it.code
                    val status = mapStatusCodeToStatus(code)

                    ApiCheckResult(
                        status = status,
                        statusCode = code,
                        responseTimeMs = elapsed,
                        errorMessage = null
                    )
                }

            } catch (e: SocketTimeoutException) {
                ApiCheckResult(
                    status = "TIMEOUT",
                    statusCode = null,
                    responseTimeMs = System.currentTimeMillis() - startTime,
                    errorMessage = "Request timeout"
                )

            } catch (e: UnknownHostException) {
                ApiCheckResult(
                    status = "NETWORK_ERROR",
                    statusCode = null,
                    responseTimeMs = System.currentTimeMillis() - startTime,
                    errorMessage = "No internet or host not found"
                )

            } catch (e: Exception) {
                ApiCheckResult(
                    status = "ERROR",
                    statusCode = null,
                    responseTimeMs = System.currentTimeMillis() - startTime,
                    errorMessage = e.message ?: "Unknown error"
                )
            }
        }
    }

    private fun buildRequest(api: ApiEndpointEntity): Request {
        val builder = Request.Builder()
            .url(api.url)

        applyHeaders(builder, api.headersJson)

        val method = api.method.uppercase()

        val jsonMediaType = "application/json; charset=utf-8".toMediaType()

        val body = api.bodyJson
            ?.toRequestBody(jsonMediaType)

        when (method) {
            "GET" -> builder.get()

            "HEAD" -> builder.head()

            "POST" -> builder.post(
                body ?: "{}".toRequestBody(jsonMediaType)
            )

            "PUT" -> builder.put(
                body ?: "{}".toRequestBody(jsonMediaType)
            )

            "PATCH" -> builder.patch(
                body ?: "{}".toRequestBody(jsonMediaType)
            )

            "DELETE" -> {
                if (body != null) {
                    builder.delete(body)
                } else {
                    builder.delete()
                }
            }

            else -> builder.get()
        }

        return builder.build()
    }

    private fun applyHeaders(
        builder: Request.Builder,
        headersJson: String?
    ) {
        if (headersJson.isNullOrBlank()) return

        try {
            val json = JSONObject(headersJson)
            val keys = json.keys()

            while (keys.hasNext()) {
                val key = keys.next()
                val value = json.optString(key)
                builder.addHeader(key, value)
            }

        } catch (_: Exception) {
            // Ignore invalid headers JSON.
        }
    }

    private fun mapStatusCodeToStatus(code: Int): String {
        return when (code) {
            in 200..299 -> "UP"
            in 300..399 -> "REDIRECT"
            401, 403 -> "UNAUTHORIZED"
            in 400..499 -> "CLIENT_ERROR"
            in 500..599 -> "DOWN"
            else -> "UNKNOWN"
        }
    }
}