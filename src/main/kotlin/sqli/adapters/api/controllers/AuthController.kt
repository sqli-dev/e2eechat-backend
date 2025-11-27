package sqli.adapters.api.controllers

import org.springframework.http.server.reactive.ServerHttpResponse
import org.springframework.web.bind.annotation.*
import sqli.adapters.api.dto.AliasDTO
import sqli.adapters.api.dto.ContactDTO
import sqli.adapters.api.dto.SessionDTO
import sqli.domain.service.dto.InfoDTO
import sqli.common.security.JwtUtil
import sqli.common.security.LoggedUser
import sqli.common.security.clearJWT
import sqli.common.security.setJWT
import sqli.domain.entity.User
import sqli.domain.service.AuthService

@Suppress("unused")
@RestController
@RequestMapping("/auth")
class AuthController(
    private val authService: AuthService
) {

    @PostMapping("/session")
    fun session(@RequestBody dto: SessionDTO, response: ServerHttpResponse): InfoDTO {
        val user = authService.session(dto.login, dto.password)
        response.setJWT(JwtUtil.from(user.id))
        return InfoDTO(if (user.username.isEmpty()) "user.define" else "user.logged")
    }

    @PostMapping("/contact")
    fun contact(@RequestBody dto: ContactDTO, @LoggedUser user: User): InfoDTO {
        authService.contact(user, dto.username, dto.alias)
        return InfoDTO("Contact info updated successfully")
    }

    @PostMapping("/alias")
    fun alias(@RequestBody dto: AliasDTO, @LoggedUser user: User): InfoDTO {
        authService.alias(user, dto.alias)
        return InfoDTO("Alias updated successfully")
    }

    @PostMapping("/wipe")
    fun wipe(@RequestBody dto: SessionDTO, response: ServerHttpResponse): InfoDTO {
        val removed = authService.deleteUser(dto.login, dto.password)
        response.clearJWT()
        return InfoDTO(removed)
    }
}