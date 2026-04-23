package com.jk.academicvideo.util

import com.jk.academicvideo.data.model.ApiErrorCode
import com.jk.academicvideo.data.model.ApiResponse
import com.jk.academicvideo.data.model.Result
import retrofit2.Response
import java.io.IOException

/**
 * 安全的 API 调用封装 - 标准格式
 */
suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): Result<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null && body.isSuccess()) {
                body.data?.let {
                    Result.Success(it)
                } ?: Result.Success(Unit as T)
            } else {
                Result.Error(
                    body?.code ?: ApiErrorCode.UNKNOWN_ERROR.code,
                    body?.message ?: ApiErrorCode.UNKNOWN_ERROR.message
                )
            }
        } else {
            val errorCode = ApiErrorCode.fromCode(response.code())
            Result.Error(errorCode.code, errorCode.message)
        }
    } catch (e: IOException) {
        Result.Error(ApiErrorCode.NETWORK_ERROR.code, ApiErrorCode.NETWORK_ERROR.message)
    } catch (e: Exception) {
        Result.Error(ApiErrorCode.UNKNOWN_ERROR.code, e.message ?: ApiErrorCode.UNKNOWN_ERROR.message)
    }
}

/**
 * 安全的 API 调用封装 - 直接返回类型（用于登录等接口）
 */
suspend fun <T> safeApiCallDirect(call: suspend () -> Response<T>): Result<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            response.body()?.let {
                Result.Success(it)
            } ?: Result.Error(ApiErrorCode.UNKNOWN_ERROR.code, "空响应")
        } else {
            // 尝试解析错误信息
            val errorBody = response.errorBody()?.string()
            val message = try {
                val errorJson = errorBody?.let { com.google.gson.JsonParser.parseString(it) }
                (errorJson as? com.google.gson.JsonObject)?.get("detail")?.asString
                    ?: errorJson?.asString
                    ?: "请求失败"
            } catch (e: Exception) {
                errorBody ?: "请求失败"
            }
            Result.Error(response.code(), message)
        }
    } catch (e: IOException) {
        Result.Error(ApiErrorCode.NETWORK_ERROR.code, ApiErrorCode.NETWORK_ERROR.message)
    } catch (e: Exception) {
        Result.Error(ApiErrorCode.UNKNOWN_ERROR.code, e.message ?: ApiErrorCode.UNKNOWN_ERROR.message)
    }
}
