package com.example.labchatapp.data.repository

import com.example.labchatapp.data.model.Chat
import com.example.labchatapp.data.model.ChatMessage
import com.example.labchatapp.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions

class ChatRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    fun getCurrentUser() = auth.currentUser

    fun logout() {
        auth.signOut()
    }

    fun getUsersListener(
        currentUid: String,
        onUpdate: (List<User>?, Exception?) -> Unit
    ): ListenerRegistration {
        return firestore.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onUpdate(null, error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val users = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(User::class.java)
                    }.filter { it.uid != currentUid }
                    onUpdate(users, null)
                }
            }
    }

    fun getUserChatsListener(
        currentUid: String,
        onUpdate: (List<Chat>?, Exception?) -> Unit
    ): ListenerRegistration {
        return firestore.collection("chats")
            .whereArrayContains("participants", currentUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onUpdate(null, error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val chats = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Chat::class.java)
                    }
                    onUpdate(chats, null)
                }
            }
    }

    fun getChatMessagesListener(
        chatId: String,
        onUpdate: (List<ChatMessage>?, Exception?) -> Unit
    ): ListenerRegistration {
        return firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onUpdate(null, error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val messages = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(ChatMessage::class.java)?.copy(messageId = doc.id)
                    }
                    onUpdate(messages, null)
                }
            }
    }

    fun sendMessage(
        myUid: String,
        otherUid: String,
        text: String,
        onResult: (Exception?) -> Unit
    ) {
        val chatId = listOf(myUid, otherUid).sorted().joinToString("_")
        val batch = firestore.batch()

        val chatRef = firestore.collection("chats").document(chatId)
        val chatData = hashMapOf<String, Any?>(
            "chatId" to chatId,
            "participants" to listOf(myUid, otherUid),
            "lastMessage" to text,
            "lastTimestamp" to FieldValue.serverTimestamp()
        )
        batch.set(chatRef, chatData, SetOptions.merge())

        val messageRef = chatRef.collection("messages").document()
        val messageData = hashMapOf<String, Any?>(
            "messageId" to messageRef.id,
            "senderId" to myUid,
            "text" to text,
            "timestamp" to FieldValue.serverTimestamp()
        )
        batch.set(messageRef, messageData)

        batch.commit()
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { onResult(it) }
    }
}