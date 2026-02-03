package com.soulconnection.chat

import android.content.Context // Added import
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.google.firebase.database.FirebaseDatabase

class ProfileSetupActivity : AppCompatActivity() {

    private var selectedGender: String = ""
    private var currentAvatarUrl: String = ""
    private lateinit var avatarImage: ImageView

    private val myUserId = "User_" + System.currentTimeMillis().toString().takeLast(4)
    private val database = FirebaseDatabase.getInstance()

    private val maleSeeds = listOf("Leo", "Adam", "Bryan", "Chase", "David", "Eric")
    private val femaleSeeds = listOf("Zoe", "Lola", "Mila", "Sara", "Emily", "Rose")
    private var currentIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        supportRequestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        try { supportActionBar?.hide() } catch (e: Exception) {}

        setContentView(R.layout.activity_profile_setup)

        showSafetyDialog()

        val btnMale = findViewById<AppCompatButton>(R.id.btnMale)
        val btnFemale = findViewById<AppCompatButton>(R.id.btnFemale)
        val btnShuffle = findViewById<ImageButton>(R.id.btnShuffle)
        val btnContinue = findViewById<AppCompatButton>(R.id.btnContinue)
        val etName = findViewById<EditText>(R.id.etRealName)
        val etAge = findViewById<EditText>(R.id.etAge)
        val etCity = findViewById<EditText>(R.id.etCity)
        avatarImage = findViewById(R.id.ivAvatar)

        // Gender Logic
        btnMale.setOnClickListener {
            selectedGender = "Male"
            btnMale.background = ContextCompat.getDrawable(this, R.drawable.btn_premium_glass)
            btnMale.setTextColor(Color.WHITE)
            btnFemale.background = ContextCompat.getDrawable(this, R.drawable.bg_glass_input)
            btnFemale.setTextColor(Color.DKGRAY)
            updateAvatar()
        }

        btnFemale.setOnClickListener {
            selectedGender = "Female"
            btnFemale.background = ContextCompat.getDrawable(this, R.drawable.btn_premium_glass)
            btnFemale.setTextColor(Color.WHITE)
            btnMale.background = ContextCompat.getDrawable(this, R.drawable.bg_glass_input)
            btnMale.setTextColor(Color.DKGRAY)
            updateAvatar()
        }

        btnShuffle.setOnClickListener {
            currentIndex++
            updateAvatar()
        }

        btnContinue.setOnClickListener {
            val name = etName.text.toString().trim()
            val age = etAge.text.toString().trim()
            val city = etCity.text.toString().trim()

            if (selectedGender.isEmpty() || name.isEmpty() || age.isEmpty() || city.isEmpty()) {
                Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (name.length > 30) {
                etName.error = "Name too long (Max 30)"
                return@setOnClickListener
            }

            val builder = AlertDialog.Builder(this)
            builder.setTitle("Confirm Details")
            builder.setMessage("⚠️ Once saved, your AGE cannot be changed.\n\nOnly your Name can be edited later.\n\nAre these details correct?")

            builder.setPositiveButton("Yes, Enter Lounge") { _, _ ->
                btnContinue.text = "Entering Lounge..."
                btnContinue.isEnabled = false

                val userMap = mapOf(
                    "realName" to name,
                    "age" to age,
                    "city" to city,
                    "gender" to selectedGender,
                    "avatarUrl" to currentAvatarUrl,
                    "isPremium" to false,
                    "isOnline" to true
                )

                database.getReference("users").child(myUserId).setValue(userMap)
                    .addOnSuccessListener {
                        // AUTO-LOGIN SAVE (Fixed Context)
                        val prefs = getSharedPreferences("GenzzData", Context.MODE_PRIVATE)
                        prefs.edit()
                            .putBoolean("PROFILE_COMPLETED", true) // MARK AS DONE
                            .putString("MY_ID", myUserId)
                            .putString("MY_AVATAR", currentAvatarUrl)
                            .apply()

                        val intent = Intent(this, LoadingLoungeActivity::class.java)
                        intent.putExtra("MY_ID", myUserId)
                        intent.putExtra("MY_AVATAR", currentAvatarUrl)
                        startActivity(intent)
                        finish()
                    }
                    .addOnFailureListener {
                        btnContinue.isEnabled = true
                        btnContinue.text = "Try Again"
                        Toast.makeText(this, "Network Error", Toast.LENGTH_SHORT).show()
                    }
            }
            builder.setNegativeButton("Edit", null)
            builder.show()
        }
    }

    private fun showSafetyDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("⚠️ Liability Disclaimer")
        builder.setMessage("By entering this Private Lounge, you agree that:\n\n" +
                "1. You are 18+ years old.\n" +
                "2. You are solely responsible for your interactions.\n" +
                "3. You will not harass or bully others.\n" +
                "4. We are not responsible for user behavior.\n\n" +
                "Do you accept these terms?")
        builder.setCancelable(false)
        builder.setPositiveButton("I Accept & Agree") { dialog, _ -> dialog.dismiss() }
        builder.setNegativeButton("Decline") { _, _ -> finish() }
        builder.show()
    }

    private fun updateAvatar() {
        var seedName = "Guest"
        val list = if (selectedGender == "Female") femaleSeeds else maleSeeds
        seedName = list[currentIndex % list.size]
        currentAvatarUrl = "https://api.dicebear.com/7.x/notionists/png?seed=$seedName"

        Glide.with(this).load(currentAvatarUrl).transform(CircleCrop()).into(avatarImage)
    }
}