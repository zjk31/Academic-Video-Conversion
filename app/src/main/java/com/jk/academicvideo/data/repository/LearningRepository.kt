package com.jk.academicvideo.data.repository

import com.jk.academicvideo.data.model.Result
import com.jk.academicvideo.data.remote.ApiService

/**
 * 学习记录仓库
 * 扩展功能暂未实现，所有方法返回失败结果
 */
class LearningRepository(private val apiService: ApiService) {

    suspend fun getLearningRecords(): Result<List<Any>> {
        return Result.Error(-1, "学习记录功能暂未开放")
    }

    suspend fun updateProgress(
        videoId: Int,
        currentTime: Float,
        progress: Float,
        completed: Boolean
    ): Result<Any> {
        return Result.Error(-1, "学习记录功能暂未开放")
    }

    suspend fun getLearningStatistics(): Result<Any> {
        return Result.Error(-1, "学习记录功能暂未开放")
    }

    suspend fun getVideoNotes(videoId: Int): Result<List<Any>> {
        return Result.Error(-1, "笔记功能暂未开放")
    }

    suspend fun addNote(videoId: Int, timestamp: Float, content: String): Result<Any> {
        return Result.Error(-1, "笔记功能暂未开放")
    }

    suspend fun deleteNote(noteId: Int): Result<Unit> {
        return Result.Error(-1, "笔记功能暂未开放")
    }

}
