package com.soulconnection.chat

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class VipActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { supportActionBar?.hide() } catch (e: Exception) {}
        setContentView(R.layout.activity_vip)

        val btnBuy = findViewById<Button>(R.id.btnBuyVip)

        btnBuy.setOnClickListener {
            startPayment()
        }
    }

    private fun startPayment() {
        // 1. Setup the Payment Details
        val upiId = "murarinani01-1@okhdfcbank"
        val name = "Genzz App"
        val note = "Genzz VIP Subscription"
        val amount = "5.00"

        val uri = Uri.parse("upi://pay").buildUpon()
            .appendQueryParameter("pa", upiId)
            .appendQueryParameter("pn", name)
            .appendQueryParameter("tn", note)
            .appendQueryParameter("am", amount)
            .appendQueryParameter("cu", "INR")
            .build()

        // 2. Launch the Payment App
        val intent = Intent(Intent.ACTION_VIEW)
        intent.data = uri

        val chooser = Intent.createChooser(intent, "Pay with...")

        try {
            paymentLauncher.launch(chooser)
        } catch (e: Exception) {
            Toast.makeText(this, "No UPI App found (GPay, PhonePe, etc.)", Toast.LENGTH_SHORT).show()
        }
    }

    // 3. Handle the Result (Did they pay?)
    private val paymentLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        // Note: UPI Apps return data differently. This is a basic check.
        if (result.resultCode == Activity.RESULT_OK || result.resultCode == 11) {
            val data = result.data?.getStringExtra("response") ?: ""
            checkPaymentStatus(data)
        } else {
            // Sometimes result is cancelled but data might say success (UPI quirk)
            Toast.makeText(this, "Payment Cancelled or Failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkPaymentStatus(data: String) {
        val isSuccess = data.lowercase().contains("success")

        if (isSuccess) {
            // A. ACTIVATE VIP
            val sharedPref = getSharedPreferences("GenzzData", Context.MODE_PRIVATE)
            val editor = sharedPref.edit()
            editor.putBoolean("IS_VIP_USER", true)
            editor.apply()

            // B. Show Message & Close
            Toast.makeText(this, "Payment Successful! VIP Activated 💎", Toast.LENGTH_LONG).show()
            finish() // Go back to main app
        } else {
            Toast.makeText(this, "Payment Failed. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }
}