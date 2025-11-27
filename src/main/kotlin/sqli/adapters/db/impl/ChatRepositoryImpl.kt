package sqli.adapters.db.impl

import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import sqli.adapters.db.Database
import sqli.adapters.db.entity.ChatMessageEntity
import sqli.adapters.db.entity.ChatSessionEntity
import sqli.domain.entity.chat.ChatMessage
import sqli.domain.repository.ChatRepository
import sqli.domain.entity.Chat

@Repository
open class ChatRepositoryImpl(private val db: Database) : ChatRepository {

    override fun createSession(userA: Int, userB: Int): Chat {
        val session = Chat(
            userA = userA, userB = userB
        )
        val entity = ChatSessionEntity.fromDomain(session)
        db.save(entity)
        return session.copy(id = entity.id)
    }

    override fun getSession(userA: Int, userB: Int): Chat? = db.select(
        ChatSessionEntity::class, "(userA = :userA AND userB = :userB) OR (userA = :userB AND userB = :userA)", mapOf(
            "userA" to userA, "userB" to userB
        )
    ).firstOrNull()?.toDomain()

    override fun getSession(sessionId: Int): Chat? = db.select(
        ChatSessionEntity::class, "id = :sessionId", mapOf(
            "sessionId" to sessionId
        )
    ).firstOrNull()?.toDomain()

    override fun getMessages(sessionId: Int): List<ChatMessage> {
        return getMessages(sessionId, 20, 0)
    }

    override fun getMessages(sessionId: Int, limit: Int, offset: Int): List<ChatMessage> {
        val session =
            db.select(
                ChatSessionEntity::class, "id = :sessionId",
                mapOf("sessionId" to sessionId)
            ).firstOrNull()
                ?: return emptyList()
        val messages = session.messages.map { ChatMessage(it.senderId, it.message) }
        val from = offset.coerceAtMost(messages.size)
        val to = (from + limit).coerceAtMost(messages.size)
        return if (from >= to) emptyList() else messages.subList(from, to)
    }

    override fun getLastMessages(sessionId: Int): List<ChatMessage> {
        return getLastMessages(sessionId, 20, 0)
    }

    override fun getLastMessages(sessionId: Int, limit: Int, offset: Int): List<ChatMessage> {
        val session =
            db.select(ChatSessionEntity::class, "id = :sessionId", mapOf("sessionId" to sessionId)).firstOrNull()
                ?: return emptyList()
        val messages = session.messages.sortedBy { it.id }.map { ChatMessage(it.senderId, it.message) }
        val total = messages.size
        val from = (total - offset - limit).coerceAtLeast(0)
        val to = (total - offset).coerceAtMost(total)
        return if (from >= to) emptyList() else messages.subList(from, to)
    }

    override fun saveMessage(sessionId: Int, message: ChatMessage): Boolean {
        val chatSession = db.findById(ChatSessionEntity::class, sessionId) ?: return false
        val chatMessageEntity = ChatMessageEntity.fromDomain(message, chatSession)
        db.save(chatMessageEntity)
        return true
    }

    override fun saveHash(sessionId: Int, hash: ChatMessage): Boolean {
        val sessionDomain = getSession(sessionId) ?: return false

        val updatedDomain = sessionDomain.copy(
            hashA = if (sessionDomain.userA == hash.senderId) hash.serialize() else sessionDomain.hashA,
            hashB = if (sessionDomain.userB == hash.senderId) hash.serialize() else sessionDomain.hashB
        )

        db.save(ChatSessionEntity.fromDomain(updatedDomain))
        return true
    }

    override fun hashHint(sessionId: Int, hint: String): Boolean {
        val sessionDomain = getSession(sessionId) ?: return false

        val updatedDomain = sessionDomain.copy(
            hint = hint
        )

        db.save(ChatSessionEntity.fromDomain(updatedDomain))
        return true
    }

    override fun hashHint(sessionId: Int): String? {
        return getSession(sessionId)?.hint
    }

    override fun isEncrypted(sessionId: Int): Boolean {
        val chatSession = getSession(sessionId) ?: return false
        return chatSession.hashA != null && chatSession.hashA == chatSession.hashB
    }

    @Transactional
    override fun wipeCorrelations(userId: Int): Boolean {
        val results = db.select(
            ChatSessionEntity::class, "userA = :userId OR userB = :userId", mapOf(
                "userId" to userId,
            )
        )
        results.forEach {
            db.deleteById(ChatSessionEntity::class, it.id)
        }
        return results.isNotEmpty()
    }
}