package com.example.labchatapp.data.model

import com.google.firebase.Timestamp

data class ConversationItem(
    val user: User,
    val lastMessage: String = "",
    val lastTimestamp: Timestamp? = null
)