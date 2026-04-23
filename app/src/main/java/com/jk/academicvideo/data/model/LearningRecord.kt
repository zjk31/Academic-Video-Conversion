package com.jk.academicvideo.data.model

import com.google.gson.annotations.SerializedName

/**
 * 学习记录
 */
data class LearningRecord(
    @SerializedName("id")
    val id: Int,
    @SerializedName("video_id")
    val videoId: Int,
    @SerializedName("title")
    val title: String?,  // 视频标题
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("progress")
    val progress: Float,  // 学习进度 0-100
    @SerializedName("current_time")
    val currentTime: Float,  // 当前播放位置（秒）
    @SerializedName("completed")
    val completed: Boolean,
    @SerializedName("last_accessed")
    val lastAccessed: String,
    @SerializedName("watch_count")
    val watchCount: Int = 1  // 观看次数
)

/**
 * 学习笔记
 */
data class LearningNote(
    @SerializedName("id")
    val id: Int,
    @SerializedName("video_id")
    val videoId: Int,
    @SerializedName("timestamp")
    val timestamp: Float,  // 视频时间点
    @SerializedName("content")
    val content: String,
    @SerializedName("created_at")
    val createdAt: String
)

/**
 * 用户学习统计
 */
data class LearningStatistics(
    @SerializedName("total_videos")
    val totalVideos: Int,
    @SerializedName("completed_videos")
    val completedVideos: Int,
    @SerializedName("total_watch_time")
    val totalWatchTime: Int,  // 总观看时长（分钟）
    @SerializedName("mastered_concepts")
    val masteredConcepts: Int,
    @SerializedName("learning_streak")
    val learningStreak: Int  // 连续学习天数
)

/**
 * 更新学习进度请求
 */
data class UpdateProgressRequest(
    @SerializedName("video_id")
    val videoId: Int,
    @SerializedName("current_time")
    val currentTime: Float,
    @SerializedName("progress")
    val progress: Float,
    @SerializedName("completed")
    val completed: Boolean
)

/**
 * 添加笔记请求
 */
data class AddNoteRequest(
    @SerializedName("video_id")
    val videoId: Int,
    @SerializedName("timestamp")
    val timestamp: Float,
    @SerializedName("content")
    val content: String
)
