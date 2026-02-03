package com.soulconnection.chat

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop

class UserAdapter(
    private val context: Context,
    private val userList: ArrayList<User>,
    private val myUserId: String,
    private val myAvatarUrl: String
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val currentUser = userList[position]

        // 1. SAFETY: Check if context is valid (Prevents crash if activity closed)
        if ((context as? android.app.Activity)?.isDestroyed == true) return

        // 2. ANIMATION (Safe)
        try {
            holder.itemView.startAnimation(AnimationUtils.loadAnimation(context, R.anim.item_animation_fall_down))
        } catch (e: Exception) {}

        // 3. TEXT DATA
        holder.txtName.text = currentUser.realName ?: "Genzz User"

        // 4. IMAGE LOADING (Safe)
        if (!currentUser.avatarUrl.isNullOrEmpty()) {
            try {
                Glide.with(context)
                    .load(currentUser.avatarUrl)
                    .transform(CircleCrop())
                    .placeholder(android.R.drawable.sym_def_app_icon)
                    .error(android.R.drawable.sym_def_app_icon)
                    .into(holder.imgAvatar)
            } catch (e: Exception) {
                // If Glide fails, set default
                holder.imgAvatar.setImageResource(android.R.drawable.sym_def_app_icon)
            }
        } else {
            holder.imgAvatar.setImageResource(android.R.drawable.sym_def_app_icon)
        }

        // 5. STATUS LOGIC
        if (currentUser.isTyping) {
            holder.txtLocation.text = "Typing..."
            holder.txtLocation.setTextColor(Color.parseColor("#FF69B4"))
            holder.viewDot.visibility = View.VISIBLE
        } else if (currentUser.isOnline) {
            holder.txtLocation.text = "Online"
            holder.txtLocation.setTextColor(Color.parseColor("#4CAF50"))
            holder.viewDot.visibility = View.VISIBLE
        } else {
            holder.txtLocation.text = "Offline"
            holder.txtLocation.setTextColor(Color.GRAY)
            holder.viewDot.visibility = View.GONE
        }

        // 6. BADGE LOGIC
        if (currentUser.unreadCount > 0) {
            holder.txtBadge?.visibility = View.VISIBLE
            holder.txtBadge?.text = currentUser.unreadCount.toString()
        } else {
            holder.txtBadge?.visibility = View.GONE
        }

        // 7. CLICK LOGIC
        holder.itemView.setOnClickListener {
            val intent = Intent(context, ChatActivity::class.java)
            val roomId = getRoomId(myUserId, currentUser.uid ?: "")

            intent.putExtra("ROOM_ID", roomId)
            intent.putExtra("MY_ID", myUserId)
            intent.putExtra("MY_AVATAR", myAvatarUrl)
            intent.putExtra("OTHER_USER_NAME", currentUser.realName)
            intent.putExtra("OTHER_AVATAR", currentUser.avatarUrl)

            context.startActivity(intent)
        }
    }

    private fun getRoomId(u1: String, u2: String): String {
        return if (u1 < u2) "Room_${u1}_${u2}" else "Room_${u2}_${u1}"
    }

    override fun getItemCount(): Int = userList.size

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtName: TextView = itemView.findViewById(R.id.tvMysteryName)
        val txtLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val imgAvatar: ImageView = itemView.findViewById(R.id.ivUserAvatar)
        val viewDot: View = itemView.findViewById(R.id.viewOnlineStatus)
        // Nullable because older layouts might not have it
        val txtBadge: TextView? = itemView.findViewById(R.id.tvChatIcon)
    }
}