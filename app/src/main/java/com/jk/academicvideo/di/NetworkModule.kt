package com.jk.academicvideo.di

import com.google.gson.GsonBuilder
import com.jk.academicvideo.BuildConfig
import com.jk.academicvideo.data.local.TokenManager
import com.jk.academicvideo.data.remote.ApiService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * 网络模块 - 提供 Retrofit 和 OkHttp 实例 (单例模式)
 */
object NetworkModule {

    // Token 管理器，需要在 Application 中初始化
    lateinit var tokenManager: TokenManager

    /**
     * 初始化 TokenManager
     */
    fun initTokenManager(manager: TokenManager) {
        tokenManager = manager
    }

    /**
     * 认证拦截器 - 自动添加 Token
     */
    private val authInterceptor: Interceptor
        get() = Interceptor { chain ->
            val request = chain.request().newBuilder()

            // 添加 Authorization Header
            if (::tokenManager.isInitialized) {
                tokenManager.getAuthorizationHeader()?.let {
                    request.addHeader("Authorization", it)
                }
            }

            chain.proceed(request.build())
        }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .addInterceptor(authInterceptor)
            .build()
    }

    private val gson by lazy {
        GsonBuilder().create()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    // Repository 实例
    val authRepository: com.jk.academicvideo.data.repository.AuthRepository by lazy {
        com.jk.academicvideo.data.repository.AuthRepository(apiService)
    }

    val videoRepository: com.jk.academicvideo.data.repository.VideoRepository by lazy {
        com.jk.academicvideo.data.repository.VideoRepository(apiService)
    }

    val learningRepository: com.jk.academicvideo.data.repository.LearningRepository by lazy {
        com.jk.academicvideo.data.repository.LearningRepository(apiService)
    }

}