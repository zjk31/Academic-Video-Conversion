package com.jk.academicvideo

import android.app.Application

class AcademicVideoApplication : Application() {
    
    companion object {
        lateinit var instance: AcademicVideoApplication
            private set
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}