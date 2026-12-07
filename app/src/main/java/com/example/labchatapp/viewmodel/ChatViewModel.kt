package com.example.labchatapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.labchatapp.data.model.ChatMessage
import com.example.labchatapp.data.repository.ChatRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ChatViewModel(
    private val repository: ChatRepository = ChatRepository(),
) : ViewModel() {

    val currentUid: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var messagesListener: ListenerRegistration? = null
    private var currentOtherUid: String? = null

    fun initChat(otherUid: String) {
        if (currentOtherUid == otherUid) return
        currentOtherUid = otherUid
        val chatId = listOf(currentUid, otherUid).sorted().joinToString("_")

        messagesListener?.remove()
        messagesListener = repository.getChatMessagesListener(chatId) { chatMessages, error ->
            if (error != null) {
                _toastMessage.value = error.localizedMessage ?: "Failed to load messages"
            } else {
                chatMessages?.let { _messages.value = it }
            }
        }
    }

    fun sendMessage(text: String, onSent: () -> Unit = {}) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            _toastMessage.value = "Message cannot be empty"
            return
        }

        val otherUid = currentOtherUid ?: return
        repository.sendMessage(
            myUid = currentUid,
            otherUid = otherUid,
            text = trimmed,
        ) { error ->
            if (error != null) {
                _toastMessage.value = error.localizedMessage ?: "Failed to send message"
            } else {
                onSent()
            }
        }
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        messagesListener?.remove()
        messagesListener = null
    }
}