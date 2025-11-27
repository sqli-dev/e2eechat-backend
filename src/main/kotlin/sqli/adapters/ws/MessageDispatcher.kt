package sqli.adapters.ws

import sqli.common.isHex
import sqli.common.isNumber
import sqli.domain.entity.User
import sqli.domain.service.ChatService

class MessageDispatcher(
    private val chatService: ChatService
) {
    private val MESSAGE = 0
    private val HASH = 1

    /**
     * Event dispatcher
     *
     * **General message syntax**: `'eventID:sessionID:data'`
     *
     *
     * **if eventID = 1 (hash)**: `'eventID:sessionID:hexHash.hexHint'`
     */
    fun dispatch(raw: String, user: User): String {
        if(raw.length > 10 * 1024) return "!Too much data"
        val (eventStr, sessionStr, data) = raw.split(":").takeIf { it.size == 3 } ?: return "!Invalid data syntax"

        val eventID = eventStr.toIntOrNull()
        val sessionID = sessionStr.toIntOrNull()

        if (data.length < 2 || eventID == null || sessionID == null)
            return "!Invalid event syntax"

        return try {
            val handled = when (eventID) {
                MESSAGE -> chatService.sendMessage(sessionID, user.id, data)
                HASH -> {
                    val (hash, hint) = data.split(".").takeIf { it.size == 2 }
                        ?: return "!Invalid hash data syntax"

                    val hintSaved = chatService.saveHint(sessionID, user.id, hint)
                    val hashSent = chatService.sendHash(sessionID, user.id, hash)
                    hintSaved && hashSent
                }

                else -> false
            }
            if (handled) "OK" else "!Event couldn't be handled"
        } catch (e: Exception) {
            "!${e.message ?: "Error occurred"}"
        }
    }
}