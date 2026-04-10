package com.jk.academicvideo.data.model

import com.google.gson.annotations.SerializedName

/**
 * 视频摘要数据模型
 */
data class VideoSummary(
    @SerializedName("id")
    val id: Int,
    @SerializedName("video_id")
    val videoId: Int,
    @SerializedName("full_text")
    val fullText: String,
    @SerializedName("summary")
    val summary: String,
    @SerializedName("key_points")
    val keyPoints: List<String>,
    @SerializedName("duration")
    val duration: Int,  // 视频时长（秒）
    @SerializedName("language")
    val language: String = "zh"
)

/**
 * 时间戳文本片段（用于字幕/跳转）
 */
data class TranscriptSegment(
    @SerializedName("start_time")
    val startTime: Float,  // 开始时间（秒）
    @SerializedName("end_time")
    val endTime: Float,    // 结束时间（秒）
    @SerializedName("text")
    val text: String
)

/**
 * 完整的视频摘要详情
 */
data class VideoSummaryDetail(
    @SerializedName("summary")
    val summary: VideoSummary,
    @SerializedName("transcript")
    val transcript: List<TranscriptSegment>
)
