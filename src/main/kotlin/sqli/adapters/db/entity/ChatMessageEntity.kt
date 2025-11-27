package sqli.adapters.db.entity

import jakarta.persistence.*
import sqli.domain.entity.chat.ChatMessage

@Entity
data class ChatMessageEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Int = 0,
    @ManyToOne val session: ChatSessionEntity,
    val senderId: Int,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        fun fromDomain(message: ChatMessage, session: ChatSessionEntity): ChatMessageEntity {
            return ChatMessageEntity(
                session = session,
                senderId = message.senderId,
                message = message.message,
            )
        }
    }
}