package com.jk.academicvideo.data.model

import java.util.UUID

/**
 * 视频笔记
 */
data class Note(
    val id: String = UUID.randomUUID().toString(),
    val videoId: Int,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getFormattedDate(): String {
        val sdf = java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(createdAt))
    }
}
