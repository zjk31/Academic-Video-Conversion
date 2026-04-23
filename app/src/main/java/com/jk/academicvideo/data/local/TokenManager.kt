package com.jk.academicvideo.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * Token 管理器
 */
class TokenManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "auth_prefs"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_TOKEN_TYPE = "token_type"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
    }

    /**
     * 保存 Token
     */
    fun saveToken(accessToken: String, tokenType: String = "bearer") {
        prefs.edit().apply {
            putString(KEY_ACCESS_TOKEN, accessToken)
            putString(KEY_TOKEN_TYPE, tokenType)
            apply()
        }
    }

    /**
     * 获取 Access Token
     */
    fun getAccessToken(): String? {
        return prefs.getString(KEY_ACCESS_TOKEN, null)
    }

    /**
     * 获取 Token（与getAccessToken相同，用于兼容）
     */
    fun getToken(): String? {
        return getAccessToken()
    }

    /**
     * 获取完整的 Authorization Header
     */
    fun getAuthorizationHeader(): String? {
        val token = getAccessToken() ?: return null
        val type = prefs.getString(KEY_TOKEN_TYPE, "bearer")
        return "${type?.replaceFirstChar { it.uppercase() }} $token"
    }

    /**
     * 保存用户信息
     */
    fun saveUserInfo(userId: Int, username: String) {
        prefs.edit().apply {
            putInt(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            apply()
        }
    }

    /**
     * 获取用户ID
     */
    fun getUserId(): Int {
        return prefs.getInt(KEY_USER_ID, -1)
    }

    /**
     * 获取用户名
     */
    fun getUsername(): String? {
        return prefs.getString(KEY_USERNAME, null)
    }

    /**
     * 清除所有数据（退出登录）
     */
    fun clear() {
        prefs.edit().clear().apply()
    }

    /**
     * 是否已登录
     */
    fun isLoggedIn(): Boolean {
        return getAccessToken() != null
    }
}
