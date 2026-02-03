package com.soulconnection.chat

import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.database.PropertyName

@IgnoreExtraProperties
data class User(
    var uid: String? = "",

    @get:PropertyName("realName") var realName: String? = "",
    @get:PropertyName("gender") var gender: String? = "",
    @get:PropertyName("avatarUrl") var avatarUrl: String? = "",
    @get:PropertyName("city") var city: String? = "",
    @get:PropertyName("age") var age: String? = "",
    @get:PropertyName("isOnline") var isOnline: Boolean = false,

    // Chat fields with Defaults
    var lastMessageTime: Long = 0L,
    var unreadCount: Int = 0,
    var isTyping: Boolean = false,
    var lastMessage: String = ""
) {
    // Empty constructor is REQUIRED for Firebase
    constructor() : this("", "", "", "", "", "", false, 0L, 0, false, "")
}