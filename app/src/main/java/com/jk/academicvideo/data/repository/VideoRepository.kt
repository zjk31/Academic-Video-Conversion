package com.jk.academicvideo.data.repository

import com.google.gson.Gson
import com.jk.academicvideo.data.model.PaginatedData
import com.jk.academicvideo.data.model.Result
import com.jk.academicvideo.data.model.VideoDetail
import com.jk.academicvideo.data.model.VideoItem
import com.jk.academicvideo.data.model.VideoSubmitRequest
import com.jk.academicvideo.data.model.VideoSummaryDetail
import com.jk.academicvideo.data.model.UpdateTitleRequest
import com.jk.academicvideo.data.remote.ApiService
import com.jk.academicvideo.util.Logger
import com.jk.academicvideo.util.safeApiCallDirect
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.File

/**
 * 视频仓库 - 对齐后端 API
 */
class VideoRepository(private val apiService: ApiService) {

    private val TAG = "VideoRepo"
    private val gson = Gson()

    init {
        Logger.d(TAG, "VideoRepository 初始化")
    }

    /**
     * 获取视频列表
     */
    suspend fun getVideoList(page: Int = 1, size: Int = 20): Result<List<VideoItem>> {
        return try {
            val response = apiService.getVideoList(skip = (page - 1) * size, limit = size)
            if (response.isSuccessful) {
                val paginatedData = response.body()
                if (paginatedData != null) {
                    Result.Success(paginatedData.items)
                } else {
                    Result.Error(0, "空响应")
                }
            } else {
                Result.Error(response.code(), response.errorBody()?.string() ?: "请求失败")
            }
        } catch (e: Exception) {
            Result.Error(-1, e.message ?: "未知错误")
        }
    }

    /**
     * 获取视频详情
     */
    suspend fun getVideoDetail(videoId: Int): Result<VideoDetail> {
        return safeApiCallDirect {
            apiService.getVideoDetail(videoId)
        }
    }

    /**
     * 提交视频URL
     */
    suspend fun submitVideoUrl(url: String, title: String? = null): Result<Map<String, Any>> {
        return try {
            Logger.d(TAG, "提交视频URL: $url, 标题: $title")
            val request = VideoSubmitRequest(url = url, title = title)
            val response = apiService.submitVideoUrl(request)

            Logger.d(TAG, "响应状态码: ${response.code()}")
            if (response.isSuccessful) {
                Logger.d(TAG, "提交成功")
                Result.Success(response.body() ?: emptyMap())
            } else {
                val errorBody = response.errorBody()?.string()
                Logger.e(TAG, "提交失败: ${response.code()}, $errorBody")
                Result.Error(response.code(), errorBody ?: "提交失败")
            }
        } catch (e: Exception) {
            Logger.e(TAG, "提交异常: ${e.javaClass.simpleName}: ${e.message}")
            Result.Error(-1, e.message ?: "未知错误")
        }
    }

    /**
     * 上传本地视频文件
     */
    suspend fun uploadVideoFile(file: File, title: String? = null): Result<Map<String, Any>> {
        return try {
            val mimeType = getMimeType(file.name)
            Logger.d(TAG, "准备上传文件: ${file.name}, MIME: $mimeType, 大小: ${file.length()}")

            val requestBody = file.asRequestBody(mimeType.toMediaTypeOrNull())
            val filePart = MultipartBody.Part.createFormData("file", file.name, requestBody)
            val titleBody = title?.toRequestBody("text/plain".toMediaTypeOrNull())

            Logger.d(TAG, "发送请求到 /videos/upload")
            val response = apiService.uploadVideoFile(filePart, titleBody)

            Logger.d(TAG, "响应状态码: ${response.code()}")
            if (response.isSuccessful) {
                Logger.d(TAG, "上传成功，响应体: ${response.body()}")
                Result.Success(response.body() ?: emptyMap())
            } else {
                val errorBody = response.errorBody()?.string()
                Logger.e(TAG, "上传失败，错误码: ${response.code()}, 错误信息: $errorBody")
                Result.Error(response.code(), errorBody ?: "上传失败")
            }
        } catch (e: Exception) {
            Logger.e(TAG, "上传异常: ${e.javaClass.simpleName}: ${e.message}")
            Result.Error(-1, e.message ?: "未知错误")
        }
    }

    /**
     * 根据文件扩展名获取 MIME 类型
     */
    private fun getMimeType(fileName: String): String {
        return when (fileName.substringAfterLast('.', "").lowercase()) {
            "mp4" -> "video/mp4"
            "avi" -> "video/x-msvideo"
            "mov" -> "video/quicktime"
            "mkv" -> "video/x-matroska"
            "wmv" -> "video/x-ms-wmv"
            "flv" -> "video/x-flv"
            "webm" -> "video/webm"
            else -> "application/octet-stream"
        }
    }

    /**
     * 删除视频
     */
    suspend fun deleteVideo(videoId: Int): Result<Unit> {
        return try {
            val response = apiService.deleteVideo(videoId)
            Logger.d(TAG, "删除视频响应: code=${response.code()}, successful=${response.isSuccessful}")
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                val errorBody = response.errorBody()?.string()
                Logger.e(TAG, "删除失败: ${response.code()}, $errorBody")
                Result.Error(response.code(), errorBody ?: "删除失败")
            }
        } catch (e: Exception) {
            Logger.e(TAG, "删除异常: ${e.javaClass.simpleName}: ${e.message}")
            Result.Error(-1, e.message ?: "未知错误")
        }
    }

    /**
     * 获取视频摘要详情
     */
    suspend fun getVideoSummary(videoId: Int): Result<VideoSummaryDetail> {
        return safeApiCallDirect {
            apiService.getVideoSummary(videoId)
        }
    }

    /**
     * 获取按分钟分段的转写文稿（用于时间轴UI）
     */
    suspend fun getTranscriptByMinute(videoId: Int): Result<Map<String, Any>> {
        return try {
            val response = apiService.getVideoTranscriptByMinute(videoId)
            if (response.isSuccessful) {
                Result.Success(response.body() ?: emptyMap())
            } else {
                Result.Error(response.code(), response.errorBody()?.string() ?: "获取文稿失败")
            }
        } catch (e: Exception) {
            Result.Error(-1, e.message ?: "未知错误")
        }
    }

    /**
     * 修改视频标题
     */
    suspend fun updateVideoTitle(videoId: Int, newTitle: String): Result<VideoDetail> {
        return try {
            val request = UpdateTitleRequest(newTitle = newTitle)
            val response = apiService.updateVideoTitle(videoId, request)
            Logger.d(TAG, "修改标题响应: code=${response.code()}, successful=${response.isSuccessful}")
            if (response.isSuccessful) {
                Result.Success(response.body() ?: throw Exception("空响应体"))
            } else {
                val errorBody = response.errorBody()?.string()
                Logger.e(TAG, "修改标题失败: ${response.code()}, $errorBody")
                Result.Error(response.code(), errorBody ?: "修改标题失败")
            }
        } catch (e: Exception) {
            Logger.e(TAG, "修改标题异常: ${e.javaClass.simpleName}: ${e.message}")
            Result.Error(-1, e.message ?: "未知错误")
        }
    }
}
