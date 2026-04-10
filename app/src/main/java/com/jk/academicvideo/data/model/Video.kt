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
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("url")
    val url: String,
    @SerializedName("thumbnail_url")
    val thumbnailUrl: String? = null,
    @SerializedName("status")
    val status: String,
    @SerializedName("duration")
    val duration: Int = 0,  // 视频时长（秒）
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("view_count")
    val viewCount: Int = 0
)

/**
 * 视频详情数据模型
 */
data class VideoDetail(
    @SerializedName("id")
    val id: Int,
    @SerializedName("title")
    val title: String?,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("url")
    val url: String,
    @SerializedName("thumbnail_url")
    val thumbnailUrl: String? = null,
    @SerializedName("status")
    val status: String,
    @SerializedName("duration")
    val duration: Int = 0,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("error_msg")
    val errorMsg: String? = null,
    @SerializedName("has_summary")
    val hasSummary: Boolean = false,  // 是否有摘要
    @SerializedName("has_knowledge_graph")
    val hasKnowledgeGraph: Boolean = false  // 是否有知识图谱
)

/**
 * 视频上传请求
 */
data class UploadVideoRequest(
    @SerializedName("title")
    val title: String,
    @SerializedName("description")
    val description: String? = null
)

/**
 * 视频上传响应
 */
data class UploadVideoResponse(
    @SerializedName("video_id")
    val videoId: Int,
    @SerializedName("upload_url")
    val uploadUrl: String? = null  // 直接上传时使用
)

/**
 * 视频状态枚举
 */
enum class VideoStatus(val value: String) {
    PENDING("pending"),       // 待处理
    PROCESSING("processing"), // 处理中（语音转文字、生成摘要）
    COMPLETED("completed"),   // 已完成
    FAILED("failed")          // 处理失败
}