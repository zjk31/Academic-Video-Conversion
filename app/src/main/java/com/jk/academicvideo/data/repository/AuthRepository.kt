package com.jk.academicvideo.data.repository

import com.jk.academicvideo.data.model.ApiResponse
import com.jk.academicvideo.data.model.AuthResponse
import com.jk.academicvideo.data.model.LoginRequest
import com.jk.academicvideo.data.model.RegisterRequest
import com.jk.academicvideo.data.model.Result
import com.jk.academicvideo.data.model.UserInfo
import com.jk.academicvideo.data.remote.ApiService
import com.jk.academicvideo.util.safeApiCall

/**
 * 用户认证仓库
 */
class AuthRepository(private val apiService: ApiService) {

    /**
     * 用户注册
     */
    suspend fun register(username: String, email: String, password: String): Result<AuthResponse> {
        return safeApiCall {
            apiService.register(RegisterRequest(username, email, password))
        }
    }

    /**
     * 用户登录
     */
    suspend fun login(username: String, password: String): Result<AuthResponse> {
        return safeApiCall {
            apiService.login(LoginRequest(username, password))
        }
    }

    /**
     * 获取当前用户信息
     */
    suspend fun getCurrentUser(): Result<UserInfo> {
        return safeApiCall {
            apiService.getCurrentUser()
        }
    }
}
