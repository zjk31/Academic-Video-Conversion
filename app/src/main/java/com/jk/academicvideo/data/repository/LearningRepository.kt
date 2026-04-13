package com.jk.academicvideo.data.repository

import com.jk.academicvideo.data.model.AddNoteRequest
import com.jk.academicvideo.data.model.KnowledgeGraph
import com.jk.academicvideo.data.model.LearningNote
import com.jk.academicvideo.data.model.LearningRecord
import com.jk.academicvideo.data.model.LearningStatistics
import com.jk.academicvideo.data.model.Result
import com.jk.academicvideo.data.model.UpdateProgressRequest
import com.jk.academicvideo.data.remote.ApiService
import com.jk.academicvideo.util.safeApiCall

/**
 * 学习记录仓库
 */
class LearningRepository(private val apiService: ApiService) {

    /**
     * 获取学习记录列表
     */
    suspend fun getLearningRecords(): Result<List<LearningRecord>> {
        return safeApiCall {
            apiService.getLearningRecords()
        }
    }

    /**
     * 更新学习进度
     */
    suspend fun updateProgress(
        videoId: Int,
        currentTime: Float,
        progress: Float,
        completed: Boolean
    ): Result<LearningRecord> {
        return safeApiCall {
            apiService.updateProgress(
                UpdateProgressRequest(videoId, currentTime, progress, completed)
            )
        }
    }

    /**
     * 获取学习统计
     */
    suspend fun getLearningStatistics(): Result<LearningStatistics> {
        return safeApiCall {
            apiService.getLearningStatistics()
        }
    }

    /**
     * 获取视频笔记
     */
    suspend fun getVideoNotes(videoId: Int): Result<List<LearningNote>> {
        return safeApiCall {
            apiService.getVideoNotes(videoId)
        }
    }

    /**
     * 添加笔记
     */
    suspend fun addNote(videoId: Int, timestamp: Float, content: String): Result<LearningNote> {
        return safeApiCall {
            apiService.addNote(videoId, AddNoteRequest(videoId, timestamp, content))
        }
    }

    /**
     * 删除笔记
     */
    suspend fun deleteNote(noteId: Int): Result<Unit> {
        return safeApiCall {
            apiService.deleteNote(noteId)
        }
    }

    /**
     * 获取相关节点
     */
    suspend fun getRelatedNodes(nodeId: String): Result<KnowledgeGraph> {
        return safeApiCall {
            apiService.getRelatedNodes(nodeId)
        }
    }
}
