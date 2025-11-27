package sqli.adapters.api.controllers

import org.springframework.web.bind.annotation.*
import sqli.adapters.api.dto.InitChatDTO
import sqli.domain.service.dto.InfoDTO
import sqli.common.security.LoggedUser
import sqli.domain.entity.User
import sqli.domain.service.ChatService
import sqli.domain.service.dto.NewChatDTO

@Suppress("unused")
@RestController
@RequestMapping("/chat")
class ChatController(
    private val chatService: ChatService,
) {

    @PostMapping("/init")
    fun initChat(@RequestBody dto: InitChatDTO, @LoggedUser user: User): NewChatDTO {
        val chat = chatService.startChat(user.id, dto.user)
        return NewChatDTO(chat.id)
    }
}