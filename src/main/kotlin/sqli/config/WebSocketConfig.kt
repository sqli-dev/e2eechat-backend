package sqli.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.HandlerMapping
import org.springframework.web.reactive.handler.SimpleUrlHandlerMapping
import org.springframework.web.reactive.socket.server.support.WebSocketHandlerAdapter
import sqli.adapters.ws.ChatWebSocketHandler

@Configuration
open class WebSocketConfig(
    private val chatWebSocketHandler: ChatWebSocketHandler
) {
    @Bean
    open fun webSocketHandlerMapping(): HandlerMapping {
        return SimpleUrlHandlerMapping(mapOf("/ws/chat" to chatWebSocketHandler), 10)
    }

    @Bean
    open fun handlerAdapter() = WebSocketHandlerAdapter()
}