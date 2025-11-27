package sqli.domain.entity

import sqli.domain.entity.chat.ChatMessage

data class Chat(
    val id: Int = 0,
    val userA: Int,
    val userB: Int,
    val hashA: String? = null,
    val hashB: String? = null,
    val hint: String? = null,
    val messages: List<ChatMessage> = listOf()
)