package com.soulconnection.chat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView

class LoadingLoungeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        try { supportActionBar?.hide() } catch (e: Exception) {}

        setContentView(R.layout.activity_loading_lounge)

        var myUserId = intent.getStringExtra("MY_ID")
        var myAvatarUrl = intent.getStringExtra("MY_AVATAR")

        // 1. Double Check Storage if Intent is empty
        if (myUserId.isNullOrEmpty()) {
            val prefs = getSharedPreferences("GenzzData", Context.MODE_PRIVATE)
            myUserId = prefs.getString("MY_ID", "")
            myAvatarUrl = prefs.getString("MY_AVATAR", "")
        }

        // 2. Safety Net: If no User ID found, go back to Login (don't crash)
        if (myUserId.isNullOrEmpty()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // 3. The Transition Logic
        Handler(Looper.getMainLooper()).postDelayed({

            // Explicitly create Intent for Dashboard
            val intent = Intent(this@LoadingLoungeActivity, DashboardActivity::class.java)
            intent.putExtra("MY_ID", myUserId)
            intent.putExtra("MY_AVATAR", myAvatarUrl)

            // CRITICAL FIX: Only clear task if you want to prevent going back.
            // Using just these flags is safer than CLEAR_TOP for this transition.
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)

            startActivity(intent)

            // Smooth Fade
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

            // Finish this activity
            finish()

        }, 4000) // 4 Seconds
    }
}