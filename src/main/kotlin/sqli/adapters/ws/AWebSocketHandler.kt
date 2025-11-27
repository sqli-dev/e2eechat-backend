package sqli.adapters.ws

import org.springframework.web.reactive.socket.CloseStatus
import org.springframework.web.reactive.socket.WebSocketHandler
import org.springframework.web.reactive.socket.WebSocketSession
import reactor.core.publisher.Mono
import sqli.common.security.JwtUtil
import sqli.domain.entity.User
import sqli.domain.service.UserService

abstract class AWebSocketHandler(
    private val userService: UserService
) : WebSocketHandler {

    final override fun handle(session: WebSocketSession): Mono<Void> {
        val token = session.handshakeInfo.cookies["Authorization"]?.firstOrNull()?.value
        val user = token?.let { JwtUtil.parse(it, userService) } ?: return session.close(CloseStatus.NOT_ACCEPTABLE)

        return session.receive()
            .flatMap { msg ->
                val payload = msg.payloadAsText
                onMessage(user, payload, session)
            }
            .then()
    }


    abstract fun onMessage(user: User, message: String, session: WebSocketSession): Mono<Void>
}