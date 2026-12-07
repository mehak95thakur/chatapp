package com.example.labchatapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.labchatapp.data.model.Chat
import com.example.labchatapp.data.model.ConversationItem
import com.example.labchatapp.data.model.User
import com.example.labchatapp.data.repository.ChatRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ConversationsViewModel(
    private val repository: ChatRepository = ChatRepository(),
) : ViewModel() {

    val currentUid: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val _conversations = MutableStateFlow<List<ConversationItem>>(emptyList())
    val conversations: StateFlow<List<ConversationItem>> = _conversations.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var usersListener: ListenerRegistration? = null
    private var chatsListener: ListenerRegistration? = null

    private var usersList: List<User> = emptyList()
    private var chatsMap: Map<String, Chat> = emptyMap()

    init {
        startListeners()
    }

    private fun startListeners() {
        val uid = currentUid
        if (uid.isEmpty()) return

        usersListener?.remove()
        chatsListener?.remove()

        usersListener = repository.getUsersListener(currentUid = uid) { users, error ->
            if (error != null) {
                _toastMessage.value = error.localizedMessage ?: "Failed to load users"
            } else if (users != null) {
                usersList = users
                updateConversations()
            }
        }

        chatsListener = repository.getUserChatsListener(currentUid = uid) { chats, error ->
            if (error != null) {
                _toastMessage.value = error.localizedMessage ?: "Failed to load chats"
            } else if (chats != null) {
                chatsMap = chats.associateBy { it.chatId }
                updateConversations()
            }
        }
    }

    private fun updateConversations() {
        val uid = currentUid
        val items = usersList.map { otherUser ->
            val expectedChatId = listOf(uid, otherUser.uid).sorted().joinToString("_")
            val chat = chatsMap[expectedChatId]
            val lastMessage = chat?.lastMessage ?: ""
            val lastTimestamp = chat?.lastTimestamp
            ConversationItem(
                user = otherUser,
                lastMessage = lastMessage,
                lastTimestamp = lastTimestamp,
            )
        }

        val sortedItems = items.sortedWith { item1, item2 ->
            val t1 = item1.lastTimestamp
            val t2 = item2.lastTimestamp
            if ((t1 != null) && (t2 != null)) {
                t2.compareTo(t1)
            } else if (t1 != null) {
                -1
            } else if (t2 != null) {
                1
            } else {
                item1.user.name.compareTo(item2.user.name, ignoreCase = true)
            }
        }

        _conversations.value = sortedItems
    }

    fun logout(onLoggedOut: () -> Unit) {
        repository.logout()
        onLoggedOut()
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        usersListener?.remove()
        usersListener = null
        chatsListener?.remove()
        chatsListener = null
    }
}