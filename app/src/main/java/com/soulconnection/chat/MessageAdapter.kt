package com.soulconnection.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop

class MessageAdapter(
    private val messageList: ArrayList<Message>,
    private val currentUserId: String
) : RecyclerView.Adapter<MessageAdapter.MessageViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_message, parent, false)
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val currentMessage = messageList[position]

        if (currentMessage.senderId == currentUserId) {
            // SENT (Right)
            holder.sentBubble.text = currentMessage.text
            holder.sentBubble.visibility = View.VISIBLE
            holder.sentAvatar.visibility = View.VISIBLE

            holder.receivedBubble.visibility = View.GONE
            holder.receivedAvatar.visibility = View.GONE

            // Load Avatar
            if (currentMessage.avatarUrl != null) {
                Glide.with(holder.itemView.context)
                    .load(currentMessage.avatarUrl)
                    .transform(CircleCrop())
                    .into(holder.sentAvatar)
            }
        } else {
            // RECEIVED (Left)
            holder.receivedBubble.text = currentMessage.text
            holder.receivedBubble.visibility = View.VISIBLE
            holder.receivedAvatar.visibility = View.VISIBLE

            holder.sentBubble.visibility = View.GONE
            holder.sentAvatar.visibility = View.GONE

            if (currentMessage.avatarUrl != null) {
                Glide.with(holder.itemView.context)
                    .load(currentMessage.avatarUrl)
                    .transform(CircleCrop())
                    .into(holder.receivedAvatar)
            }
        }
    }

    override fun getItemCount(): Int = messageList.size

    class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val sentBubble: TextView = itemView.findViewById(R.id.tvSentMessage)
        val sentAvatar: ImageView = itemView.findViewById(R.id.ivSentAvatar)

        val receivedBubble: TextView = itemView.findViewById(R.id.tvReceivedMessage)
        val receivedAvatar: ImageView = itemView.findViewById(R.id.ivReceivedAvatar)
    }
}