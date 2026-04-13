package com.jk.academicvideo.data.remote

import com.jk.academicvideo.data.model.AddNoteRequest
import com.jk.academicvideo.data.model.ApiResponse
import com.jk.academicvideo.data.model.AuthResponse
import com.jk.academicvideo.data.model.KnowledgeGraph
import com.jk.academicvideo.data.model.LearningNote
import com.jk.academicvideo.data.model.LearningRecord
import com.jk.academicvideo.data.model.LearningStatistics
import com.jk.academicvideo.data.model.LoginRequest
import com.jk.academicvideo.data.model.PaginatedData
import com.jk.academicvideo.data.model.RegisterRequest
import com.jk.academicvideo.data.model.UpdateProgressRequest
import com.jk.academicvideo.data.model.UploadVideoRequest
import com.jk.academicvideo.data.model.UploadVideoResponse
import com.jk.academicvideo.data.model.UserInfo
import com.jk.academicvideo.data.model.VideoDetail
import com.jk.academicvideo.data.model.VideoItem
import com.jk.academicvideo.data.model.VideoKnowledgeGraph
import com.jk.academicvideo.data.model.VideoSummaryDetail
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * API 接口定义
 */
interface ApiService {

    // ==================== 用户认证 ====================

    @POST("users/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<AuthResponse>>

    @POST("users/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthResponse>>

    @GET("users/me")
    suspend fun getCurrentUser(): Response<ApiResponse<UserInfo>>

    // ==================== 视频管理 ====================

    @GET("videos/")
    suspend fun getVideoList(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 20
    ): Response<ApiResponse<PaginatedData<VideoItem>>>

    @GET("videos/{video_id}")
    suspend fun getVideoDetail(@Path("video_id") videoId: Int): Response<ApiResponse<VideoDetail>>

    @POST("videos/")
    suspend fun createVideo(@Body request: UploadVideoRequest): Response<ApiResponse<UploadVideoResponse>>

    @DELETE("videos/{video_id}")
    suspend fun deleteVideo(@Path("video_id") videoId: Int): Response<ApiResponse<Unit>>

    // ==================== 视频摘要 ====================

    @GET("videos/{video_id}/summary")
    suspend fun getVideoSummary(@Path("video_id") videoId: Int): Response<ApiResponse<VideoSummaryDetail>>

    @POST("videos/{video_id}/summary")
    suspend fun generateSummary(@Path("video_id") videoId: Int): Response<ApiResponse<Unit>>

    // ==================== 知识图谱 ====================

    @GET("videos/{video_id}/knowledge-graph")
    suspend fun getVideoKnowledgeGraph(@Path("video_id") videoId: Int): Response<ApiResponse<VideoKnowledgeGraph>>

    @POST("videos/{video_id}/knowledge-graph")
    suspend fun generateKnowledgeGraph(@Path("video_id") videoId: Int): Response<ApiResponse<Unit>>

    @GET("knowledge-graph/nodes/{node_id}/related")
    suspend fun getRelatedNodes(@Path("node_id") nodeId: String): Response<ApiResponse<KnowledgeGraph>>

    // ==================== 学习记录 ====================

    @GET("learning/records")
    suspend fun getLearningRecords(): Response<ApiResponse<List<LearningRecord>>>

    @POST("learning/progress")
    suspend fun updateProgress(@Body request: UpdateProgressRequest): Response<ApiResponse<LearningRecord>>

    @GET("learning/statistics")
    suspend fun getLearningStatistics(): Response<ApiResponse<LearningStatistics>>

    // ==================== 学习笔记 ====================

    @GET("videos/{video_id}/notes")
    suspend fun getVideoNotes(@Path("video_id") videoId: Int): Response<ApiResponse<List<LearningNote>>>

    @POST("videos/{video_id}/notes")
    suspend fun addNote(
        @Path("video_id") videoId: Int,
        @Body request: AddNoteRequest
    ): Response<ApiResponse<LearningNote>>

    @DELETE("notes/{note_id}")
    suspend fun deleteNote(@Path("note_id") noteId: Int): Response<ApiResponse<Unit>>
}