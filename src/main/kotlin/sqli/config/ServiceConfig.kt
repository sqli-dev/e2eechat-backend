package sqli.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import sqli.domain.repository.ChatRepository
import sqli.domain.repository.UserRepository
import sqli.domain.service.AuthService
import sqli.domain.service.ChatService
import sqli.domain.service.UserService

@Suppress("unused")
@Configuration
open class ServiceConfig {
    @Bean
    open fun authServiceBean(userRepository: UserRepository, chatRepository: ChatRepository): AuthService {
        return AuthService(userRepository, chatRepository)
    }

    @Bean
    open fun userServiceBean(userRepository: UserRepository): UserService {
        return UserService(userRepository)
    }

    @Bean
    open fun chatServiceBean(userRepository: UserRepository, chatRepository: ChatRepository): ChatService {
        return ChatService(userRepository, chatRepository)
    }
}