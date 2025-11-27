package sqli.adapters.api.resolvers

import org.springframework.core.MethodParameter
import org.springframework.http.server.reactive.ServerHttpRequest
import org.springframework.stereotype.Component
import org.springframework.web.reactive.BindingContext
import org.springframework.web.reactive.result.method.HandlerMethodArgumentResolver
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono
import sqli.common.security.JwtUtil
import sqli.common.security.LoggedUser
import sqli.domain.BadRequestException
import sqli.domain.entity.User
import sqli.domain.service.UserService

@Component
open class LoggedUserResolver(
    private val userService: UserService
) : HandlerMethodArgumentResolver {

    override fun supportsParameter(parameter: MethodParameter): Boolean {
        return parameter.hasParameterAnnotation(LoggedUser::class.java) &&
                parameter.parameterType == User::class.java
    }

    override fun resolveArgument(
        parameter: MethodParameter,
        bindingContext: BindingContext,
        exchange: ServerWebExchange
    ): Mono<Any> {
        val request: ServerHttpRequest = exchange.request

        val token = request.cookies.getFirst("Authorization")?.value
            ?: return Mono.error(BadRequestException("Unauthorized"))

        val user = try {
            JwtUtil.parse(token, userService)
        } catch (e: Exception) {
            return Mono.error(BadRequestException("Unauthorized"))
        }
        if(user == null)
            return Mono.error(BadRequestException("Unauthorized"))

        return Mono.just(user)
    }
}