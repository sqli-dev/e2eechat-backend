package sqli.domain.service

import sqli.common.isHex
import sqli.common.isSHA512
import sqli.domain.BadRequestException
import sqli.domain.entity.chat.ChatMessage
import sqli.domain.repository.ChatRepository
import sqli.domain.entity.Chat
import sqli.domain.repository.UserRepository

open class ChatService(
    private val userRepository: UserRepository, private val chatRepository: ChatRepository
) {
    fun startChat(userId: Int, username: String): Chat {
        //we assume userId is correct based on @LoggedUser annotation
        val recipient = userRepository.findByUsername(username) ?: throw BadRequestException("Recipient not found")

        return chatRepository.getSession(userId, recipient.id) ?: chatRepository.createSession(userId, recipient.id)
    }

    private fun getSession(sessionId: Int): Chat? {
        return chatRepository.getSession(sessionId)
    }

    private fun isInChat(chat: Chat, userId: Int): Boolean {
        return chat.userA == userId || chat.userB == userId
    }

    fun sendMessage(sessionId: Int, userId: Int, message: String): Boolean {
        val chat = getSession(sessionId) ?: throw BadRequestException("Chat doesn't exist")

        if (!isInChat(chat, userId)) throw BadRequestException("Can't access chat")
        if (!chatRepository.isEncrypted(sessionId)) throw BadRequestException("Chat isn't encrypted")


        if (!message.isHex()) throw BadRequestException("Invalid message format")

        return chatRepository.saveMessage(sessionId, ChatMessage(userId, message))
    }

    fun sendHash(sessionId: Int, userId: Int, hash: String): Boolean {
        val chat = getSession(sessionId) ?: throw BadRequestException("Chat doesn't exist")

        if (!isInChat(chat, userId)) throw BadRequestException("Can't access chat")
        if (chatRepository.isEncrypted(sessionId)) throw BadRequestException("Chat is already encrypted.")

        if (listOf(chat.hashA, chat.hashB).mapNotNull { ChatMessage.deserialize(it) }.any { it.senderId == userId }) {
            throw BadRequestException("You've already provided encryption hash")
        }

        if (!hash.isSHA512()) throw BadRequestException("Invalid hash format")

        return chatRepository.saveHash(sessionId, ChatMessage(userId, hash))
    }

    fun saveHint(sessionId: Int, userId: Int, hint: String): Boolean {
        val chat = getSession(sessionId) ?: throw BadRequestException("Chat doesn't exist")

        if (!isInChat(chat, userId)) throw BadRequestException("Can't access chat")
        if (chatRepository.isEncrypted(sessionId)) throw BadRequestException("Chat is already encrypted.")

        if(chat.userA != userId) throw BadRequestException("Only the chat creator can define a hint")
        if(!hint.isHex()) throw BadRequestException("Hint must be in a hex format")

        return chatRepository.hashHint(sessionId,hint)
    }
}