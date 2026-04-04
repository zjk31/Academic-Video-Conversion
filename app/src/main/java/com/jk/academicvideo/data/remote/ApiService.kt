package com.jk.academicvideo.data.remote

import com.jk.academicvideo.data.model.AuthResponse
import com.jk.academicvideo.data.model.LoginRequest
import com.jk.academicvideo.data.model.RegisterRequest
import com.jk.academicvideo.data.model.UserInfo
import com.jk.academicvideo.data.model.VideoDetail
import com.jk.academicvideo.data.model.VideoListResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * API 接口定义
 */
interface ApiService {

    // ==================== 用户认证 ====================

    @POST("users/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("users/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("users/me")
    suspend fun getCurrentUser(): Response<UserInfo>

    // ==================== 视频管理 ====================

    @GET("videos/")
    suspend fun getVideoList(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 20
    ): Response<VideoListResponse>

    @GET("videos/{video_id}")
    suspend fun getVideoDetail(@Path("video_id") videoId: Int): Response<VideoDetail>

    // TODO: 添加更多接口（上传视频、获取文稿、获取摘要、知识图谱等）
}