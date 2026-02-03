package com.soulconnection.chat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ProfileEditActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etName: EditText
    private lateinit var etCity: EditText
    private lateinit var etAge: EditText
    private lateinit var ivAvatar: ImageView
    private lateinit var btnSave: Button

    private val database = FirebaseDatabase.getInstance().getReference("users")
    private var myUserId = ""
    private var currentAvatarUrl = ""
    private var isEditing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { supportActionBar?.hide() } catch (e: Exception) {}
        setContentView(R.layout.activity_profile_edit)

        myUserId = intent.getStringExtra("MY_ID") ?: ""
        if (myUserId.isEmpty()) {
            val prefs = getSharedPreferences("GenzzData", Context.MODE_PRIVATE)
            myUserId = prefs.getString("MY_ID", "") ?: ""
        }

        etEmail = findViewById(R.id.etEmail)
        etName = findViewById(R.id.etEditName)
        etCity = findViewById(R.id.etEditCity)
        etAge = findViewById(R.id.etEditAge)
        ivAvatar = findViewById(R.id.ivProfileAvatar)
        btnSave = findViewById(R.id.btnSaveChanges)

        // 1. Back Button
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        // 2. Load Data
        loadUserData()

        // 3. Edit Toggle
        findViewById<View>(R.id.btnEnableEdit).setOnClickListener {
            toggleEditing(true)
        }

        // 4. Save Logic
        btnSave.setOnClickListener { saveChanges() }

        // 5. Logout Logic
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            // Clear Prefs
            val prefs = getSharedPreferences("GenzzData", Context.MODE_PRIVATE)
            prefs.edit().clear().apply()

            // Sign Out Firebase
            FirebaseAuth.getInstance().signOut()

            // Go to Splash
            val intent = Intent(this, SplashActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // Avatar Shuffle (Only if editing)
        ivAvatar.setOnClickListener {
            if (isEditing) {
                val random = (1000..9999).random()
                currentAvatarUrl = "https://api.dicebear.com/7.x/avataaars/png?seed=$random&mouth=smile"
                Glide.with(this).load(currentAvatarUrl).transform(CircleCrop()).into(ivAvatar)
            }
        }
    }

    private fun loadUserData() {
        // Load Email from Auth
        val user = FirebaseAuth.getInstance().currentUser
        etEmail.setText(user?.email ?: "No Email")

        // Load Details from DB
        database.child(myUserId).get().addOnSuccessListener {
            if (it.exists()) {
                val u = it.getValue(User::class.java)
                etName.setText(u?.realName)
                etCity.setText(u?.city)
                etAge.setText(u?.age)
                currentAvatarUrl = u?.avatarUrl ?: ""

                if (currentAvatarUrl.isNotEmpty()) {
                    Glide.with(this).load(currentAvatarUrl).transform(CircleCrop()).into(ivAvatar)
                }
            }
        }
    }

    private fun toggleEditing(enable: Boolean) {
        isEditing = enable
        etName.isEnabled = enable
        etCity.isEnabled = enable
        // Age remains disabled usually, but enable if you want
        // etAge.isEnabled = enable

        btnSave.visibility = if (enable) View.VISIBLE else View.GONE

        if (enable) Toast.makeText(this, "Editing Enabled", Toast.LENGTH_SHORT).show()
    }

    private fun saveChanges() {
        val updates = mapOf<String, Any>(
            "realName" to etName.text.toString(),
            "city" to etCity.text.toString(),
            "avatarUrl" to currentAvatarUrl
        )
        database.child(myUserId).updateChildren(updates).addOnSuccessListener {
            Toast.makeText(this, "Updated!", Toast.LENGTH_SHORT).show()
            toggleEditing(false) // Lock again
        }
    }
}