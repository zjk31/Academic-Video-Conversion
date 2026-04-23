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
 * 视频详情数据模型 - 对齐后端返回
 * 后端返回: id, title, url, status, created_at, error_msg, transcription, summary, keywords, sections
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
    val errorMsg: String? = null,
    // 核心数据字段（后端直接返回）
    @SerializedName("transcription")
    val transcription: String? = null,  // 语音转写文本
    @SerializedName("summary")
    val summary: String? = null,  // 摘要文本
    @SerializedName("keywords")
    val keywords: List<Keyword>? = null,  // 关键词列表
    @SerializedName("sections")
    val sections: List<VideoSection>? = null  // 章节信息
)

/**
 * 关键词
 */
data class Keyword(
    @SerializedName("term")
    val term: String,  // 关键词
    @SerializedName("weight")
    val weight: Double = 1.0,  // 权重
    @SerializedName("category")
    val category: String = "概念"  // 分类
)

/**
 * 视频章节 - 按时间线分段的脉络结构
 */
data class VideoSection(
    @SerializedName("title")
    val title: String,           // 章节标题
    @SerializedName("start_time")
    val startTime: Float,       // 开始时间（秒）
    @SerializedName("end_time")
    val endTime: Float,         // 结束时间（秒）
    @SerializedName("content")
    val content: String? = null  // 该时间段的内容摘要
)

/**
 * 视频状态枚举
 */
enum class VideoStatus(val value: String) {
    PENDING("pending"),       // 待处理
    PROCESSING("processing"), // 处理中
    COMPLETED("completed"),   // 已完成
    FAILED("failed")          // 处理失败
}

/**
 * 字幕片段 - 用于转写文本解析
 */
data class TranscriptSegment(
    val startTime: Float,
    val endTime: Float,
    val text: String
)

/**
 * 按分钟分段的文稿 - 时间轴UI专用
 * 字段名对齐后端API: minute, time_label, start_time, end_time, text
 */
data class TranscriptMinute(
    @SerializedName("minute")
    val minute: Int,           // 分钟数（0, 1, 2, ...）
    @SerializedName("time_label")
    val timeLabel: String,     // 时间标签 "00:00", "01:00", ...
    @SerializedName("start_time")
    val startTime: Float,      // 开始时间（秒）
    @SerializedName("end_time")
    val endTime: Float,        // 结束时间（秒）
    @SerializedName("text")
    val text: String           // 该分钟内的文本
)

/**
 * 视频摘要详情 - 对齐后端返回的 summary 字段
 */
data class VideoSummaryDetail(
    @SerializedName("summary")
    val summary: String,  // 摘要文本
    @SerializedName("keywords")
    val keywords: List<Keyword> = emptyList(),  // 关键词
    @SerializedName("sections")
    val sections: List<VideoSection> = emptyList()  // 章节
)

/**
 * 提交视频请求 - 对齐后端 API
 */
data class VideoSubmitRequest(
    @SerializedName("url")
    val url: String,
    @SerializedName("title")
    val title: String? = null
)

/**
 * 修改视频标题请求
 */
data class UpdateTitleRequest(
    @SerializedName("new_title")
    val newTitle: String
)
