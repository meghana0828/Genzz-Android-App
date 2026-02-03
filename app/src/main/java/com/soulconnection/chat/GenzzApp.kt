package com.soulconnection.chat

import android.app.Application
import androidx.emoji2.text.EmojiCompat
import androidx.emoji2.bundled.BundledEmojiCompatConfig

class GenzzApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize High-Quality Emojis
        val config = BundledEmojiCompatConfig(this)
        EmojiCompat.init(config)
    }
}