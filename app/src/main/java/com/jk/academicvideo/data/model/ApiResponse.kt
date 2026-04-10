package com.jk.academicvideo.data.model

import com.google.gson.annotations.SerializedName

/**
 * 通用 API 响应包装类
 */
data class ApiResponse<T>(
    @SerializedName("code")
    val code: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: T?
) {
    fun isSuccess(): Boolean = code == 200
}

/**
 * 分页请求参数
 */
data class PaginationParams(
    val page: Int = 1,
    val size: Int = 20
)

/**
 * 分页响应数据
 */
data class PaginatedData<T>(
    @SerializedName("items")
    val items: List<T>,
    @SerializedName("total")
    val total: Int,
    @SerializedName("page")
    val page: Int,
    @SerializedName("size")
    val size: Int,
    @SerializedName("pages")
    val pages: Int
) {
    fun hasMore(): Boolean = page < pages
}

/**
 * API 错误码枚举
 */
enum class ApiErrorCode(val code: Int, val message: String) {
    SUCCESS(200, "成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权，请重新登录"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    NETWORK_ERROR(-1, "网络连接失败"),
    UNKNOWN_ERROR(-2, "未知错误");

    companion object {
        fun fromCode(code: Int): ApiErrorCode {
            return values().find { it.code == code } ?: UNKNOWN_ERROR
        }
    }
}

/**
 * API 结果封装类（用于 Repository 层返回）
 */
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val code: Int, val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}
