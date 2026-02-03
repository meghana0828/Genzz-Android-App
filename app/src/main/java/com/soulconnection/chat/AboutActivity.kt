package com.soulconnection.chat

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { supportActionBar?.hide() } catch (e: Exception) {}
        setContentView(R.layout.activity_about)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        // --- MURARI LINKS ---
        setupEmail(R.id.btnMurariEmail, "begarimurari@gmail.com")
        setupLink(R.id.btnMurariLinkedin, "https://www.linkedin.com/in/murari-b-178517330/")
        setupLink(R.id.btnMurariInsta, "https://instagram.com/nani_x_018")

        // --- MEGHANA LINKS ---
        setupEmail(R.id.btnMeghanaEmail, "meghanagoud0828@gmail.com")
        setupLink(R.id.btnMeghanaLinkedin, "https://www.linkedin.com/in/b-meghana-484723353/")
        setupLink(R.id.btnMeghanaInsta, "https://instagram.com/__meghuuu14__")
    }

    private fun setupEmail(buttonId: Int, email: String) {
        findViewById<ImageButton>(buttonId).setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:") // Only email apps
                putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
                putExtra(Intent.EXTRA_SUBJECT, "Genzz App Inquiry")
            }
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "No Email App Found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupLink(buttonId: Int, url: String) {
        findViewById<ImageButton>(buttonId).setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Cannot open link", Toast.LENGTH_SHORT).show()
            }
        }
    }
}