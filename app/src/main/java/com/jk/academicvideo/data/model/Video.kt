package com.jk.academicvideo.data.model

import com.google.gson.annotations.SerializedName

/**
 * 视频列表项数据模型
 */
data class VideoItem(
    @SerializedName("id")
    val id: Int,
    @SerializedName("title")
    val title: String?,
    @SerializedName("url")
    val url: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("created_at")
    val createdAt: String
)

/**
 * 视频列表响应
 */
data class VideoListResponse(
    @SerializedName("total")
    val total: Int,
    @SerializedName("items")
    val items: List<VideoItem>
)

/**
 * 视频详情数据模型
 */
data class VideoDetail(
    @SerializedName("id")
    val id: Int,
    @SerializedName("title")
    val title: String?,
    @SerializedName("url")
    val url: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("error_msg")
    val errorMsg: String?
)

/**
 * 视频状态枚举
 */
enum class VideoStatus(val value: String) {
    PENDING("pending"),
    PROCESSING("processing"),
    COMPLETED("completed"),
    FAILED("failed")
}