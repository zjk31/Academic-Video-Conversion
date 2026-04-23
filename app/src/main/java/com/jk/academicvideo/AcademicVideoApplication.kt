package com.jk.academicvideo

import android.app.Application
import android.util.Log
import com.jk.academicvideo.data.local.TokenManager
import com.jk.academicvideo.di.NetworkModule

class AcademicVideoApplication : Application() {
    
    companion object {
        lateinit var instance: AcademicVideoApplication
            private set
        
        lateinit var tokenManager: TokenManager
            private set
        
        private const val TAG = "MyApp"
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        
        Log.d(TAG, "========== Application onCreate ==========")
        Log.d(TAG, "App 启动成功！")
        Log.d(TAG, "==========================================")
        
        // 初始化 TokenManager
        tokenManager = TokenManager(this)
        NetworkModule.initTokenManager(tokenManager)
    }
}
