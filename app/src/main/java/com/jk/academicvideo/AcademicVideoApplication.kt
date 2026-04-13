package com.jk.academicvideo

import android.app.Application
import com.jk.academicvideo.data.local.TokenManager
import com.jk.academicvideo.di.NetworkModule

class AcademicVideoApplication : Application() {
    
    companion object {
        lateinit var instance: AcademicVideoApplication
            private set
        
        lateinit var tokenManager: TokenManager
            private set
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        
        // 初始化 TokenManager
        tokenManager = TokenManager(this)
        NetworkModule.initTokenManager(tokenManager)
    }
}