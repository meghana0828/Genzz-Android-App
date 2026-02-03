package com.soulconnection.chat

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.google.firebase.database.*

class ChatActivity : AppCompatActivity() {

    private var database: DatabaseReference? = null
    private var roomRef: DatabaseReference? = null

    private lateinit var messageRecyclerView: RecyclerView
    private lateinit var messageBox: EditText
    private lateinit var sendButton: Button
    private lateinit var tvOtherUser: TextView
    private lateinit var ivOtherUserAvatar: ImageView
    private lateinit var btnAction: Button
    private lateinit var btnDelete: ImageButton
    private lateinit var btnCamera: ImageButton
    private lateinit var btnEmoji: ImageButton
    private lateinit var rootLayout: ConstraintLayout

    private var messageList = ArrayList<Message>()
    private lateinit var messageAdapter: MessageAdapter

    private var roomId: String = "GlobalChat"
    private var myUserId: String = "Unknown"
    private var myAvatarUrl: String = ""
    private var otherUserAvatarUrl: String = ""

    private var currentStatus = "none"

    private val MY_UPI_ID = "murarinani01-1@okhdfcbank"
    private val MY_NAME = "Soul Connection Admin"
    private val AMOUNT = "5.00"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Force No Toolbar
        supportRequestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        try { supportActionBar?.hide() } catch (e: Exception) {}

        setContentView(R.layout.activity_chat)

        // Permission check
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        // Safe Data Retrieval
        roomId = intent.getStringExtra("ROOM_ID") ?: return finish()
        myUserId = intent.getStringExtra("MY_ID") ?: "Unknown"
        myAvatarUrl = intent.getStringExtra("MY_AVATAR") ?: ""
        val otherUserName = intent.getStringExtra("OTHER_USER_NAME") ?: "Mystery Soul"
        otherUserAvatarUrl = intent.getStringExtra("OTHER_AVATAR") ?: ""

        // Find Views
        rootLayout = findViewById(R.id.rootLayout)
        messageRecyclerView = findViewById(R.id.rvMessages)
        messageBox = findViewById(R.id.etMessage)
        sendButton = findViewById(R.id.btnSend)
        tvOtherUser = findViewById(R.id.tvOtherUserName)
        ivOtherUserAvatar = findViewById(R.id.ivOtherUser)
        btnAction = findViewById(R.id.btnUnlock)
        btnDelete = findViewById(R.id.btnDeleteChat)
        btnCamera = findViewById(R.id.btnCamera)
        btnEmoji = findViewById(R.id.btnEmoji)

        // Set UI
        tvOtherUser.text = otherUserName

        // Safe Glide Loading
        if (otherUserAvatarUrl.isNotEmpty()) {
            try {
                Glide.with(this).load(otherUserAvatarUrl).transform(CircleCrop()).placeholder(android.R.drawable.sym_def_app_icon).into(ivOtherUserAvatar)
            } catch (e: Exception) {}
        }

        tvOtherUser.setOnClickListener { showThemeDialog() }

        // Adapter
        messageAdapter = MessageAdapter(messageList, myUserId)
        messageRecyclerView.layoutManager = LinearLayoutManager(this)
        messageRecyclerView.adapter = messageAdapter

        // DB
        roomRef = FirebaseDatabase.getInstance().getReference("chatRooms").child(roomId)
        database = roomRef

        loadMessages()
        listenForStatusChanges()
        listenForThemeChanges()

        // Keyboard Logic
        messageBox.setOnClickListener { forceShowKeyboard() }
        messageBox.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) forceShowKeyboard() }

        // Buttons
        btnAction.setOnClickListener { bounceButton(it); handleButtonClick() }
        btnDelete.setOnClickListener { bounceButton(it); deleteChat() }

        btnCamera.setOnClickListener {
            bounceButton(it)
            if (currentStatus == "revealed") Toast.makeText(this, "Opening Camera...", Toast.LENGTH_SHORT).show()
            else showPremiumDialog("Sending photos is a Premium feature.")
        }

        btnEmoji.setOnClickListener {
            bounceButton(it)
            messageBox.requestFocus()
            forceShowKeyboard()
        }

        sendButton.setOnClickListener {
            bounceButton(it)
            val messageText = messageBox.text.toString().trim()
            val phoneRegex = Regex("\\b\\d{10}\\b")
            if (phoneRegex.containsMatchIn(messageText)) {
                Toast.makeText(this, "⚠️ Phone numbers restricted!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (messageText.isNotEmpty()) {
                val messageObject = Message(messageText, myUserId, myAvatarUrl)
                roomRef?.child("messages")?.push()?.setValue(messageObject)

                // Update Room Metadata for Dashboard sorting
                val updateMap = mapOf(
                    "lastMessage" to messageText,
                    "lastMessageTime" to ServerValue.TIMESTAMP,
                    "lastSender" to myUserId
                )
                roomRef?.updateChildren(updateMap)

                messageBox.setText("")
            }
        }
    }

    private fun forceShowKeyboard() {
        messageBox.postDelayed({
            messageBox.requestFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(messageBox, InputMethodManager.SHOW_IMPLICIT)
        }, 200)
    }

    private fun bounceButton(view: View) {
        view.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction {
            view.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
        }.start()
    }

    private fun showThemeDialog() {
        val themes = arrayOf("Romantic Lavender", "Deep Night", "Ocean Blue", "Pure White")
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Set Room Theme 🎨")
        builder.setItems(themes) { _, which ->
            val color = when(which) {
                0 -> "#F2E7FE"
                1 -> "#121212"
                2 -> "#E0F7FA"
                else -> "#FFFFFF"
            }
            roomRef?.child("theme")?.setValue(color)
        }
        builder.show()
    }

    private fun listenForThemeChanges() {
        roomRef?.child("theme")?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val colorHex = snapshot.getValue(String::class.java)
                if (colorHex != null) {
                    try {
                        rootLayout.setBackgroundColor(Color.parseColor(colorHex))
                        if(colorHex == "#121212") tvOtherUser.setTextColor(Color.WHITE)
                        else tvOtherUser.setTextColor(Color.parseColor("#333333"))
                    } catch (e: Exception) {}
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun handleButtonClick() {
        when (currentStatus) {
            "none" -> {
                btnAction.text = "Waiting..."
                btnAction.isEnabled = false
                roomRef?.child("request_status")?.setValue("requested")
                roomRef?.child("requester_id")?.setValue(myUserId)
                Toast.makeText(this, "Request sent!", Toast.LENGTH_SHORT).show()
            }
            "requested" -> {
                roomRef?.child("requester_id")?.get()?.addOnSuccessListener {
                    val requesterId = it.getValue(String::class.java)
                    if (requesterId == myUserId) {
                        btnAction.text = "Waiting..."
                        btnAction.isEnabled = false
                    }
                }
            }
            "approved" -> showPremiumDialog("Unlock Full Profile?")
        }
    }

    private fun showPremiumDialog(msg: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Unlock Premium")
        builder.setMessage("$msg\nPay ₹5 via UPI?")
        builder.setPositiveButton("Pay") { _, _ -> startUPIPayment() }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun startUPIPayment() {
        val uri = Uri.parse("upi://pay").buildUpon()
            .appendQueryParameter("pa", MY_UPI_ID)
            .appendQueryParameter("pn", MY_NAME)
            .appendQueryParameter("tn", "Profile Unlock")
            .appendQueryParameter("am", AMOUNT)
            .appendQueryParameter("cu", "INR")
            .build()
        val upiIntent = Intent(Intent.ACTION_VIEW)
        upiIntent.data = uri
        try {
            upiLauncher.launch(Intent.createChooser(upiIntent, "Pay with..."))
        } catch (e: Exception) {
            Toast.makeText(this, "No UPI App found", Toast.LENGTH_LONG).show()
        }
    }

    private val upiLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val responseData = result.data?.getStringExtra("response") ?: ""
        var isSuccess = false
        if (result.resultCode == Activity.RESULT_OK) {
            if (responseData.contains("Status=SUCCESS", ignoreCase = true) || responseData.contains("SUCCESS", ignoreCase = true)) {
                isSuccess = true
            }
        }
        if (isSuccess) {
            Toast.makeText(this, "Payment Verified! Unlocking...", Toast.LENGTH_LONG).show()
            roomRef?.child("request_status")?.setValue("revealed")
        } else {
            Toast.makeText(this, "Payment Failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun listenForStatusChanges() {
        roomRef?.child("request_status")?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val status = snapshot.getValue(String::class.java) ?: "none"
                currentStatus = status
                roomRef?.child("requester_id")?.get()?.addOnSuccessListener { reqSnapshot ->
                    updateUIBasedOnStatus(status, reqSnapshot.getValue(String::class.java))
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun updateUIBasedOnStatus(status: String, requesterId: String?) {
        val isMeRequester = (requesterId == myUserId)
        when (status) {
            "none" -> {
                btnAction.text = "Request Profile"
                btnAction.visibility = View.VISIBLE
                btnAction.isEnabled = true
            }
            "requested" -> {
                if (isMeRequester) {
                    btnAction.text = "Waiting..."
                    btnAction.isEnabled = false
                } else {
                    val builder = AlertDialog.Builder(this)
                    builder.setTitle("Profile Request")
                    builder.setMessage("Allow them to pay ₹5?")
                    builder.setPositiveButton("Allow") { _, _ -> roomRef?.child("request_status")?.setValue("approved") }
                    builder.setNegativeButton("Deny") { _, _ -> roomRef?.child("request_status")?.setValue("none") }
                    builder.show()
                }
            }
            "approved" -> {
                if (isMeRequester) {
                    btnAction.text = "🔒 Pay ₹5"
                    btnAction.isEnabled = true
                    btnAction.setBackgroundColor(0xFFFFD700.toInt())
                } else {
                    btnAction.text = "Pending Pay..."
                    btnAction.isEnabled = false
                }
            }
            "revealed" -> {
                tvOtherUser.text = "Verified User ✅"
                btnAction.visibility = View.GONE
            }
        }
    }

    private fun deleteChat() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Clear Conversation?")
        builder.setMessage("This will clear messages locally.")
        builder.setPositiveButton("Clear") { _, _ ->
            messageList.clear()
            messageAdapter.notifyDataSetChanged()
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun loadMessages() {
        roomRef?.child("messages")?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                messageList.clear()
                for (postSnapshot in snapshot.children) {
                    val message = postSnapshot.getValue(Message::class.java)
                    if (message != null) messageList.add(message)
                }
                messageAdapter.notifyDataSetChanged()
                if (messageList.isNotEmpty()) messageRecyclerView.scrollToPosition(messageList.size - 1)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}