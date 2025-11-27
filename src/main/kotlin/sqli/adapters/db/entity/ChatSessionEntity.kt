package sqli.adapters.db.entity

import jakarta.persistence.*
import sqli.domain.entity.Chat

@Entity
@Table(name = "chat_sessions")
data class ChatSessionEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Int = 0,

    @Column(nullable = false) val userA: Int,

    @Column(nullable = false) val userB: Int,

    @Column(nullable = true) val hashA: String? = null,
    @Column(nullable = true) val hashB: String? = null,
    @Column(nullable = true) val hint: String? = null,

    @OneToMany(mappedBy = "session", cascade = [CascadeType.ALL], orphanRemoval = true)
    val messages: MutableList<ChatMessageEntity> = mutableListOf()
) {
    companion object {
        fun fromDomain(chat: Chat): ChatSessionEntity {
            val entity = ChatSessionEntity(
                userA = chat.userA,
                userB = chat.userB,
                hashA = chat.hashA,
                hashB = chat.hashB,
                hint = chat.hint
            )
            return entity
        }
    }

    fun toDomain(): Chat {
        return Chat(
            id = id,
            userA = userA,
            userB = userB,
            hashA = hashA,
            hashB = hashB,
            hint = hint
        )
    }
}