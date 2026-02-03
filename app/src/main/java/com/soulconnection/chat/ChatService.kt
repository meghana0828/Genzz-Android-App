package com.soulconnection.chat

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.google.firebase.database.*

class ChatService : Service() {

    private lateinit var database: DatabaseReference
    private var myUserId: String = ""

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // 1. Get User ID
        myUserId = intent?.getStringExtra("MY_ID") ?: ""

        // 2. Start Sticky (Keeps running)
        if (myUserId.isNotEmpty()) {
            createNotificationChannel()
            startForegroundServiceNotification() // Starts hidden
            listenForMessages()
        }

        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)

            // 1. SILENT CHANNEL (Hidden)
            val serviceChannel = NotificationChannel(
                "GenzzService",
                "System",
                NotificationManager.IMPORTANCE_MIN
            )
            manager.createNotificationChannel(serviceChannel)

            // 2. LOUD CHANNEL (Messages)
            val msgChannel = NotificationChannel(
                "GenzzMessages",
                "Private Messages",
                NotificationManager.IMPORTANCE_HIGH
            )
            msgChannel.enableLights(true)
            msgChannel.lightColor = Color.MAGENTA
            msgChannel.enableVibration(true)
            manager.createNotificationChannel(msgChannel)
        }
    }

    private fun startForegroundServiceNotification() {
        val notification = NotificationCompat.Builder(this, "GenzzService")
            .setContentTitle("Genzz")
            .setContentText("Active")
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()

        // 1. Start the service (Required)
        startForeground(1, notification)

        // 2. THE TRICK: Remove the notification from status bar immediately
        // This keeps the service running but hides the icon
        stopForeground(false)
    }

    private fun listenForMessages() {
        database = FirebaseDatabase.getInstance().getReference("chatRooms")

        database.addChildEventListener(object : ChildEventListener {
            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                if (snapshot.key?.contains(myUserId) == true) {
                    val lastSender = snapshot.child("lastSender").getValue(String::class.java)
                    val lastMessage = snapshot.child("lastMessage").getValue(String::class.java) ?: "New Message"
                    val senderName = snapshot.child("lastSenderName").getValue(String::class.java) ?: "New Message"

                    if (lastSender != null && lastSender != myUserId) {
                        showNewMessageNotification(senderName, lastMessage)
                    }
                }
            }
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun showNewMessageNotification(title: String, message: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val intent = Intent(this, DashboardActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(this, "GenzzMessages")
            .setContentTitle(title)
            .setContentText("Tap to view secure message 🔒")
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setColor(Color.parseColor("#FF69B4"))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    override fun onDestroy() {
        // Try to restart if killed
        val broadcastIntent = Intent(this, ChatService::class.java)
        broadcastIntent.putExtra("MY_ID", myUserId)
        startService(broadcastIntent)
        super.onDestroy()
    }
}