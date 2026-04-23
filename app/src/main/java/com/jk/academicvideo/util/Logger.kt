package com.jk.academicvideo.util

import android.util.Log

/**
 * 日志工具类
 */
object Logger {
    
    fun d(tag: String, message: String) {
        Log.d("JK_$tag", message)
    }
    
    fun e(tag: String, message: String) {
        Log.e("JK_$tag", message)
    }
    
    fun e(tag: String, message: String, tr: Throwable) {
        Log.e("JK_$tag", message, tr)
    }
    
    fun w(tag: String, message: String) {
        Log.w("JK_$tag", message)
    }
}
