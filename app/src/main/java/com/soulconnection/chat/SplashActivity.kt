package com.soulconnection.chat

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.airbnb.lottie.LottieAnimationView
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Handle System Splash
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // Full Screen
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        try { supportActionBar?.hide() } catch (e: Exception) {}

        setContentView(R.layout.activity_splash)

        val bgLottie = findViewById<LottieAnimationView>(R.id.lottieBackground)
        val overlay = findViewById<View>(R.id.viewOverlay)
        val textGenzz = findViewById<View>(R.id.tvAppName)
        val logo = findViewById<View>(R.id.ivLogo)
        val tagline = findViewById<View>(R.id.tvTagline)

        // --- ANIMATION SEQUENCE ---

        // 1. Text Fades IN (1s)
        val textIn = ObjectAnimator.ofFloat(textGenzz, "alpha", 0f, 1f).setDuration(1000)
        val textMoveIn = ObjectAnimator.ofFloat(textGenzz, "translationY", 50f, 0f).setDuration(1000)

        // 2. Text Fades OUT (0.8s)
        val textOut = ObjectAnimator.ofFloat(textGenzz, "alpha", 1f, 0f).setDuration(800)
        textOut.startDelay = 1500 // Wait 1.5s so user can read it

        // 3. Logo/BG/Tagline Fade IN (1.5s) - Starts AFTER text is gone
        val logoIn = ObjectAnimator.ofFloat(logo, "alpha", 0f, 1f).setDuration(1500)
        val bgIn = ObjectAnimator.ofFloat(bgLottie, "alpha", 0f, 1f).setDuration(1500)
        val overlayIn = ObjectAnimator.ofFloat(overlay, "alpha", 0f, 1f).setDuration(1500)
        val taglineIn = ObjectAnimator.ofFloat(tagline, "alpha", 0f, 1f).setDuration(1500)

        // Slight scale effect for Logo
        val logoScaleX = ObjectAnimator.ofFloat(logo, "scaleX", 0.8f, 1.0f).setDuration(1500)
        val logoScaleY = ObjectAnimator.ofFloat(logo, "scaleY", 0.8f, 1.0f).setDuration(1500)

        // Play Sequence
        val sequence = AnimatorSet()
        sequence.play(textIn).with(textMoveIn)
        sequence.play(textOut).after(textIn)
        sequence.play(logoIn).with(bgIn).with(overlayIn).with(taglineIn).with(logoScaleX).with(logoScaleY).after(textOut)

        sequence.interpolator = AccelerateDecelerateInterpolator()
        sequence.start()

        // 4. CHECK LOGIN & NAVIGATE (Total 8s)
        Handler(Looper.getMainLooper()).postDelayed({
            checkLoginStatus()
        }, 8000)
    }

    private fun checkLoginStatus() {
        // --- REAL LOGIN CHECK ---
        val currentUser = FirebaseAuth.getInstance().currentUser
        val prefs = getSharedPreferences("GenzzData", Context.MODE_PRIVATE)
        val isProfileDone = prefs.getBoolean("PROFILE_COMPLETED", false)
        val savedId = prefs.getString("MY_ID", "")
        val savedAvatar = prefs.getString("MY_AVATAR", "")

        if (currentUser != null && isProfileDone && !savedId.isNullOrEmpty()) {
            // Logged In -> Loading Lounge
            val intent = Intent(this, LoadingLoungeActivity::class.java)
            intent.putExtra("MY_ID", savedId)
            intent.putExtra("MY_AVATAR", savedAvatar)
            startActivity(intent)
        } else {
            // Not Logged In -> Login Page
            startActivity(Intent(this, MainActivity::class.java))
        }

        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }
}