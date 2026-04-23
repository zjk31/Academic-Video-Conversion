package com.jk.academicvideo.data.remote

import com.jk.academicvideo.data.model.AuthResponse
import com.jk.academicvideo.data.model.UserInfo
import com.jk.academicvideo.data.model.VideoItem
import com.jk.academicvideo.data.model.VideoDetail
import com.jk.academicvideo.data.model.VideoSubmitRequest
import com.jk.academicvideo.data.model.VideoSummaryDetail
import com.jk.academicvideo.data.model.PaginatedData
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.PUT

interface ApiService {

    // 用户认证 - 直接返回响应（无包装）
    @FormUrlEncoded
    @POST("users/register")
    suspend fun register(
        @Field("username") username: String,
        @Field("email") email: String,
        @Field("password") password: String
    ): Response<AuthResponse>

    @FormUrlEncoded
    @POST("users/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Response<AuthResponse>

    @GET("users/me")
    suspend fun getCurrentUser(): Response<UserInfo>

    // 视频管理
    @GET("videos/")
    suspend fun getVideoList(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 20
    ): Response<PaginatedData<VideoItem>>

    @GET("videos/{video_id}")
    suspend fun getVideoDetail(@Path("video_id") videoId: Int): Response<VideoDetail>

    @POST("videos/submit")
    suspend fun submitVideoUrl(
        @Body request: VideoSubmitRequest
    ): Response<Map<String, Any>>

    @Multipart
    @POST("videos/upload")
    suspend fun uploadVideoFile(
        @Part file: MultipartBody.Part,
        @Part("title") title: RequestBody? = null
    ): Response<Map<String, Any>>

    @DELETE("videos/{video_id}")
    suspend fun deleteVideo(@Path("video_id") videoId: Int): Response<Unit>

    @PUT("videos/{video_id}/title")
    suspend fun updateVideoTitle(
        @Path("video_id") videoId: Int,
        @Body request: com.jk.academicvideo.data.model.UpdateTitleRequest
    ): Response<VideoDetail>

    // 视频摘要与转写
    @GET("videos/{video_id}/transcript")
    suspend fun getVideoTranscript(@Path("video_id") videoId: Int): Response<Map<String, Any>>

    @GET("videos/{video_id}/transcript/by-minute")
    suspend fun getVideoTranscriptByMinute(@Path("video_id") videoId: Int): Response<Map<String, Any>>

    @GET("videos/{video_id}/summary")
    suspend fun getVideoSummary(@Path("video_id") videoId: Int): Response<VideoSummaryDetail>

}
