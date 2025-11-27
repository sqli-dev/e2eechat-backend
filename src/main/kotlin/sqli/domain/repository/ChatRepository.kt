package sqli.domain.repository

import sqli.domain.entity.chat.ChatMessage
import sqli.domain.entity.Chat

interface ChatRepository {
    fun createSession(userA: Int, userB: Int): Chat
    fun getSession(userA: Int, userB: Int): Chat?
    fun getSession(sessionId: Int): Chat?

    fun getMessages(sessionId: Int): List<ChatMessage>
    fun getMessages(sessionId: Int, limit: Int, offset: Int): List<ChatMessage>
    fun getLastMessages(sessionId: Int): List<ChatMessage>
    fun getLastMessages(sessionId: Int, limit: Int, offset: Int): List<ChatMessage>

    fun isEncrypted(sessionId: Int): Boolean
    fun saveMessage(sessionId: Int, message: ChatMessage): Boolean
    fun saveHash(sessionId: Int, hash: ChatMessage): Boolean
    fun hashHint(sessionId: Int, hint: String): Boolean
    fun hashHint(sessionId: Int): String?

    fun wipeCorrelations(userId: Int): Boolean
}