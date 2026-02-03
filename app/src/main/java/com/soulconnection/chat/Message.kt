package com.soulconnection.chat

data class Message(
    var text: String? = null,
    var senderId: String? = null,
    var avatarUrl: String? = null // Added this for Premium UI
)