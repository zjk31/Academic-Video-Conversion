package com.jk.academicvideo.data.repository

import com.jk.academicvideo.data.model.PaginatedData
import com.jk.academicvideo.data.model.Result
import com.jk.academicvideo.data.model.UploadVideoRequest
import com.jk.academicvideo.data.model.UploadVideoResponse
import com.jk.academicvideo.data.model.VideoDetail
import com.jk.academicvideo.data.model.VideoItem
import com.jk.academicvideo.data.model.VideoKnowledgeGraph
import com.jk.academicvideo.data.model.VideoSummaryDetail
import com.jk.academicvideo.data.remote.ApiService
import com.jk.academicvideo.util.safeApiCall

/**
 * 视频仓库
 */
class VideoRepository(private val apiService: ApiService) {

    /**
     * 获取视频列表
     */
    suspend fun getVideoList(page: Int = 1, size: Int = 20): Result<PaginatedData<VideoItem>> {
        return safeApiCall {
            apiService.getVideoList(skip = (page - 1) * size, limit = size)
        }
    }

    /**
     * 获取视频详情
     */
    suspend fun getVideoDetail(videoId: Int): Result<VideoDetail> {
        return safeApiCall {
            apiService.getVideoDetail(videoId)
        }
    }

    /**
     * 创建视频（上传前）
     */
    suspend fun createVideo(title: String, description: String? = null): Result<UploadVideoResponse> {
        return safeApiCall {
            apiService.createVideo(UploadVideoRequest(title, description))
        }
    }

    /**
     * 删除视频
     */
    suspend fun deleteVideo(videoId: Int): Result<Unit> {
        return safeApiCall {
            apiService.deleteVideo(videoId)
        }
    }

    /**
     * 获取视频摘要
     */
    suspend fun getVideoSummary(videoId: Int): Result<VideoSummaryDetail> {
        return safeApiCall {
            apiService.getVideoSummary(videoId)
        }
    }

    /**
     * 生成视频摘要
     */
    suspend fun generateSummary(videoId: Int): Result<Unit> {
        return safeApiCall {
            apiService.generateSummary(videoId)
        }
    }

    /**
     * 获取视频知识图谱
     */
    suspend fun getVideoKnowledgeGraph(videoId: Int): Result<VideoKnowledgeGraph> {
        return safeApiCall {
            apiService.getVideoKnowledgeGraph(videoId)
        }
    }

    /**
     * 生成视频知识图谱
     */
    suspend fun generateKnowledgeGraph(videoId: Int): Result<Unit> {
        return safeApiCall {
            apiService.generateKnowledgeGraph(videoId)
        }
    }
}
