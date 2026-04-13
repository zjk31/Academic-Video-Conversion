package com.jk.academicvideo.util

import com.jk.academicvideo.data.model.ApiErrorCode
import com.jk.academicvideo.data.model.ApiResponse
import com.jk.academicvideo.data.model.Result
import retrofit2.Response
import java.io.IOException

/**
 * 安全的 API 调用封装
 */
suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): Result<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null && body.isSuccess()) {
                body.data?.let {
                    Result.Success(it)
                } ?: Result.Success(Unit as T)  // 对于返回 Unit 的情况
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
