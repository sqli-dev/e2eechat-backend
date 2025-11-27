package sqli.adapters.ws

import org.springframework.stereotype.Component
import org.springframework.web.reactive.socket.WebSocketSession
import reactor.core.publisher.Mono
import sqli.domain.entity.User
import sqli.domain.service.ChatService
import sqli.domain.service.UserService

@Component
open class ChatWebSocketHandler(
    chatService: ChatService,
    userService: UserService
) : AWebSocketHandler(userService) {

    private val dispatcher = MessageDispatcher(chatService)


    private fun WebSocketSession.sendText(msg: String): Mono<Void> {
        return this.send(Mono.just(this.textMessage(msg)))
    }

    override fun onMessage(user: User, message: String, session: WebSocketSession): Mono<Void> {
        return session.sendText(dispatcher.dispatch(message, user))
    }
}