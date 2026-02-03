package com.soulconnection.chat

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class FeedbackActivity : AppCompatActivity() {

    private var etUserInfo: EditText? = null
    private var etMessage: EditText? = null
    private var tvAttachmentStatus: TextView? = null
    private var imageUri: Uri? = null

    // Replace with YOUR emails
    private val ADMIN_EMAILS = arrayOf("begarimurari@gmail.com", "meghanagoud0828@gmail.com")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { supportActionBar?.hide() } catch (e: Exception) {}

        // Safety Check for Layout
        try {
            setContentView(R.layout.activity_feedback)
        } catch (e: Exception) {
            finish()
            return
        }

        etUserInfo = findViewById(R.id.etUserInfo)
        etMessage = findViewById(R.id.etMessage)
        tvAttachmentStatus = findViewById(R.id.tvAttachmentStatus)
        val btnAttach = findViewById<Button>(R.id.btnAttach)
        val btnSend = findViewById<Button>(R.id.btnSendEmail)

        loadUserData()

        val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                imageUri = uri
                tvAttachmentStatus?.text = "✅ Screenshot Attached"
            }
        }

        btnAttach?.setOnClickListener {
            try { pickImage.launch("image/*") } catch (e: Exception) {
                Toast.makeText(this, "Gallery Error", Toast.LENGTH_SHORT).show()
            }
        }

        btnSend?.setOnClickListener { sendEmail() }
    }

    private fun loadUserData() {
        try {
            val prefs = getSharedPreferences("GenzzData", Context.MODE_PRIVATE)
            val id = prefs.getString("MY_ID", "Unknown")
            etUserInfo?.setText("User ID: $id\nDevice: ${android.os.Build.MODEL}")
        } catch (e: Exception) {}
    }

    private fun sendEmail() {
        val message = etMessage?.text.toString()
        val userInfo = etUserInfo?.text.toString()

        if (message.isEmpty()) {
            Toast.makeText(this, "Please describe your issue.", Toast.LENGTH_SHORT).show()
            return
        }

        val emailIntent = Intent(Intent.ACTION_SEND).apply {
            // Using "text/plain" is safer than "message/rfc822" for compatibility
            type = "text/plain"
            putExtra(Intent.EXTRA_EMAIL, ADMIN_EMAILS)
            putExtra(Intent.EXTRA_SUBJECT, "Genzz Support")
            putExtra(Intent.EXTRA_TEXT, "$userInfo\n\nIssue:\n$message")
            if (imageUri != null) {
                putExtra(Intent.EXTRA_STREAM, imageUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

        try {
            startActivity(Intent.createChooser(emailIntent, "Send Email..."))
        } catch (e: Exception) {
            Toast.makeText(this, "No Email App Found", Toast.LENGTH_SHORT).show()
        }
    }
}