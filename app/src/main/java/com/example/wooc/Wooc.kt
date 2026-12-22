package com.example.wooc

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context

class Wooc : Application() {
    companion object {
        @SuppressLint("StaticFieldLeak")
        lateinit var context: Context
    }
    override fun onCreate() {
        super.onCreate()
        context = applicationContext // 全局Context
    }
}