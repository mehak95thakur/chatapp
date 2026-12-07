package com.example.labchatapp.data.model

import com.google.firebase.Timestamp

data class Chat(
    val chatId: String = "",
    val participants: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastTimestamp: Timestamp? = null
)