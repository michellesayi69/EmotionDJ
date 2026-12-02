package com.example.emotiondj

import android.app.Application
import com.example.emotiondj.utils.NotificationHelper

class EmotionDJApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
    }
}
