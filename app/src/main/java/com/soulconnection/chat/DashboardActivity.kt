package com.soulconnection.chat

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.google.firebase.database.*

class DashboardActivity : AppCompatActivity() {

    private var userRecyclerView: RecyclerView? = null
    private var userList = ArrayList<User>()
    private var adapter: UserAdapter? = null
    private lateinit var database: DatabaseReference

    private val allUsersMap = HashMap<String, User>()
    private val myInteractionsMap = HashMap<String, User>()

    // Nullable views to prevent crash
    private var lottieMenu: LottieAnimationView? = null
    private var cvSideMenu: CardView? = null
    private var viewMenuOverlay: View? = null
    private var lottieBgHearts: LottieAnimationView? = null
    private var ivTopProfile: ImageView? = null
    private var ivMenuAvatar: ImageView? = null
    private var tvMenuName: TextView? = null

    private var isMenuOpen = false
    private var myUserId: String = ""
    private var myAvatarUrl: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { supportActionBar?.hide() } catch (e: Exception) {}

        // 1. SAFETY: Try to load layout
        try {
            setContentView(R.layout.activity_dashboard)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "UI Error. Reinstall App.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // 2. DATA RECOVERY
        val prefs = getSharedPreferences("GenzzData", Context.MODE_PRIVATE)
        myUserId = intent.getStringExtra("MY_ID") ?: prefs.getString("MY_ID", "") ?: ""
        myAvatarUrl = intent.getStringExtra("MY_AVATAR") ?: prefs.getString("MY_AVATAR", "") ?: ""

        if (myUserId.isEmpty()) {
            Toast.makeText(this, "Session Expired. Logging in...", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // 3. SETUP VIEWS (Using Safe Find)
        userRecyclerView = findViewById(R.id.rvDashboard)
        lottieMenu = findViewById(R.id.lottieMenu)
        cvSideMenu = findViewById(R.id.cvSideMenu)
        viewMenuOverlay = findViewById(R.id.viewMenuOverlay)
        lottieBgHearts = findViewById(R.id.lottieBgHearts)
        ivTopProfile = findViewById(R.id.ivTopProfile)
        ivMenuAvatar = findViewById(R.id.ivMenuAvatar)
        tvMenuName = findViewById(R.id.tvMenuName)

        // Load Avatar Safely (Initial Load from Intent)
        if (myAvatarUrl.isNotEmpty()) {
            try {
                ivTopProfile?.let { Glide.with(this).load(myAvatarUrl).transform(CircleCrop()).into(it) }
                ivMenuAvatar?.let { Glide.with(this).load(myAvatarUrl).transform(CircleCrop()).into(it) }
            } catch (e: Exception) {}
        }

        // 4. SETUP RECYCLERVIEW
        if (userRecyclerView != null) {
            adapter = UserAdapter(this, userList, myUserId, myAvatarUrl)
            userRecyclerView?.layoutManager = LinearLayoutManager(this)
            userRecyclerView?.adapter = adapter
        }

        database = FirebaseDatabase.getInstance().getReference()

        // 5. LOGIC
        setupPresenceSystem()
        fetchUsers()
        fetchChatHistory()
        checkBackgroundTheme()
        loadMyProfileData()

        // 6. START SERVICE SAFELY
        try {
            val serviceIntent = Intent(this, ChatService::class.java)
            serviceIntent.putExtra("MY_ID", myUserId)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
        } catch (e: Exception) { e.printStackTrace() }

        // 7. CLICK LISTENERS
        lottieMenu?.setOnClickListener { toggleMenu() }
        viewMenuOverlay?.setOnClickListener { if (isMenuOpen) toggleMenu() }

        // Profile Click -> Edit Page
        findViewById<CardView>(R.id.cvTopProfile)?.setOnClickListener {
            val intent = Intent(this, ProfileEditActivity::class.java)
            intent.putExtra("MY_ID", myUserId)
            startActivity(intent)
        }

        // Menu Buttons (Safe Calls)
        findViewById<Button>(R.id.btnMenuVip)?.setOnClickListener { showVipPage(); toggleMenu() }
        findViewById<Button>(R.id.btnMenuFilter)?.setOnClickListener { showVipPage(); toggleMenu() }
        findViewById<Button>(R.id.btnMenuNearby)?.setOnClickListener { showVipPage(); toggleMenu() }
        findViewById<Button>(R.id.btnMenuSettings)?.setOnClickListener { showBackgroundDialog(); toggleMenu() }

        findViewById<Button>(R.id.btnMenuFeedback)?.setOnClickListener {
            try {
                startActivity(Intent(this, FeedbackActivity::class.java))
                toggleMenu()
            } catch (e: Exception) {
                Toast.makeText(this, "Error opening Feedback", Toast.LENGTH_SHORT).show()
            }
        }

        // Use safe ID for About Button
        val btnAbout = findViewById<Button>(R.id.btnMenuAbout) ?: findViewById<Button>(R.id.btnMenuSettings) // Fallback if ID missing
        btnAbout?.setOnClickListener {
            try {
                startActivity(Intent(this, AboutActivity::class.java))
                toggleMenu()
            } catch (e: Exception) {}
        }

        findViewById<Button>(R.id.btnCloseMenu)?.setOnClickListener { toggleMenu() }

        lottieMenu?.playAnimation()
    }

    private fun loadMyProfileData() {
        if (myUserId.isEmpty()) return
        database.child("users").child(myUserId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val me = snapshot.getValue(User::class.java)
                if (me != null) {
                    tvMenuName?.text = me.realName ?: "User"
                    val avatar = me.avatarUrl ?: ""
                    if (avatar.isNotEmpty()) {
                        myAvatarUrl = avatar
                        try {
                            // SAFE CALLS (?.let) prevent crash if view is null
                            ivTopProfile?.let {
                                Glide.with(this@DashboardActivity).load(avatar).transform(CircleCrop()).into(it)
                            }
                            ivMenuAvatar?.let {
                                Glide.with(this@DashboardActivity).load(avatar).transform(CircleCrop()).into(it)
                            }
                        } catch (e: Exception) {}
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun showBackgroundDialog() {
        val options = arrayOf("✨ Animated Hearts", "🟣 Classic Gradient")
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Background")
        builder.setItems(options) { _, which ->
            val prefs = getSharedPreferences("GenzzData", Context.MODE_PRIVATE)
            if (which == 0) {
                lottieBgHearts?.visibility = View.VISIBLE
                lottieBgHearts?.playAnimation()
                prefs.edit().putBoolean("ANIMATED_BG", true).apply()
            } else {
                lottieBgHearts?.visibility = View.GONE
                lottieBgHearts?.pauseAnimation()
                prefs.edit().putBoolean("ANIMATED_BG", false).apply()
            }
        }
        builder.show()
    }

    private fun checkBackgroundTheme() {
        val prefs = getSharedPreferences("GenzzData", Context.MODE_PRIVATE)
        if (prefs.getBoolean("ANIMATED_BG", true)) {
            lottieBgHearts?.visibility = View.VISIBLE
        } else {
            lottieBgHearts?.visibility = View.GONE
        }
    }

    private fun toggleMenu() {
        if (isMenuOpen) {
            cvSideMenu?.animate()?.translationX(-1000f)?.setDuration(300)?.start()
            viewMenuOverlay?.animate()?.alpha(0f)?.setDuration(300)?.withEndAction {
                viewMenuOverlay?.visibility = View.GONE
            }?.start()
            isMenuOpen = false
        } else {
            viewMenuOverlay?.visibility = View.VISIBLE
            viewMenuOverlay?.alpha = 0f
            viewMenuOverlay?.animate()?.alpha(1f)?.setDuration(300)?.start()

            cvSideMenu?.animate()?.translationX(0f)?.setDuration(300)?.start()
            isMenuOpen = true
            lottieMenu?.playAnimation()
        }
    }

    private fun setupPresenceSystem() {
        if (myUserId.isEmpty()) return
        val myStatusRef = database.child("users").child(myUserId).child("isOnline")
        val connectedRef = FirebaseDatabase.getInstance().getReference(".info/connected")
        connectedRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.getValue(Boolean::class.java) == true) {
                    myStatusRef.setValue(true)
                    myStatusRef.onDisconnect().setValue(false)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun fetchUsers() {
        database.child("users").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                allUsersMap.clear()
                for (data in snapshot.children) {
                    try {
                        val user = data.getValue(User::class.java)
                        user?.uid = data.key
                        if (user != null && user.uid != myUserId) {
                            allUsersMap[user.uid!!] = user
                        }
                    } catch (e: Exception) {}
                }
                refreshDashboardList()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun fetchChatHistory() {
        database.child("chatRooms").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                myInteractionsMap.clear()
                for (room in snapshot.children) {
                    val roomId = room.key ?: ""
                    if (roomId.contains(myUserId)) {
                        val otherId = roomId.replace(myUserId, "").replace("Room_", "").replace("_", "")

                        val lastTime = room.child("lastMessageTime").getValue(Long::class.java) ?: 0L
                        val isTyping = room.child("typing").child(otherId).getValue(Boolean::class.java) ?: false
                        val lastMsg = room.child("lastMessage").getValue(String::class.java) ?: ""

                        val interactionData = User(
                            uid = otherId,
                            lastMessageTime = lastTime,
                            isTyping = isTyping,
                            unreadCount = if (isTyping) 1 else 0,
                            lastMessage = lastMsg
                        )
                        myInteractionsMap[otherId] = interactionData
                    }
                }
                refreshDashboardList()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun refreshDashboardList() {
        userList.clear()
        for ((userId, baseUser) in allUsersMap) {
            val interaction = myInteractionsMap[userId]
            val finalUser = baseUser.copy()
            if (interaction != null) {
                finalUser.lastMessageTime = interaction.lastMessageTime
                finalUser.isTyping = interaction.isTyping
                finalUser.lastMessage = interaction.lastMessage
                finalUser.unreadCount = interaction.unreadCount
                userList.add(finalUser)
            } else {
                if (baseUser.isOnline) {
                    finalUser.lastMessageTime = 0
                    userList.add(finalUser)
                }
            }
        }
        userList.sortWith(compareByDescending<User> { it.isTyping }
            .thenByDescending { it.lastMessageTime }
            .thenByDescending { it.isOnline })
        adapter?.notifyDataSetChanged()
    }

    private fun showVipPage() {
        try {
            startActivity(Intent(this, VipActivity::class.java))
        } catch (e: Exception) {
            Toast.makeText(this, "Error opening VIP", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        lottieMenu?.playAnimation()
        if(myUserId.isNotEmpty()) database.child("users").child(myUserId).child("isOnline").setValue(true)
    }

    override fun onDestroy() {
        super.onDestroy()
        if(myUserId.isNotEmpty()) database.child("users").child(myUserId).child("isOnline").setValue(false)
    }
}