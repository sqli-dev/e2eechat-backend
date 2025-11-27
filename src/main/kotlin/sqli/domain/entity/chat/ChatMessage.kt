package sqli.domain.entity.chat

import sqli.common.fromHex
import sqli.common.toHex

data class ChatMessage(
    val senderId: Int,
    val message: String
) {
    fun serialize() = "$senderId,${message.toHex()}"

    companion object {
        fun deserialize(data: String?): ChatMessage? {
            if (data == null) return null
            val parts = data.split(",")
            return ChatMessage(parts[0].toInt(), parts[1].fromHex())
        }
    }
}
