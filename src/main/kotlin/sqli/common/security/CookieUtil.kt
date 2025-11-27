package sqli.common.security

import lombok.NoArgsConstructor
import org.springframework.http.ResponseCookie
import org.springframework.http.server.reactive.ServerHttpResponse
import sqli.config.AppConfig

@NoArgsConstructor
data class CookieOptions(
    val maxAge: Long? = null,
    val sameSite: String = "Strict",
    val httpOnly: Boolean = true,
    val path: String = "/"
)

private val defaultOptions = CookieOptions()

fun ServerHttpResponse.setCookie(key: String, value: String, options: CookieOptions = defaultOptions) {
    val cookie = ResponseCookie.from(key, value)
        .httpOnly(options.httpOnly)
        .secure(!AppConfig.DEV)
        .sameSite(options.sameSite)
        .path(options.path)
    if (options.maxAge != null)
        cookie.maxAge(options.maxAge)

    this.addCookie(
        cookie.build()
    )
}

fun ServerHttpResponse.setJWT(value: String) {
    setCookie("Authorization", value)
}

fun ServerHttpResponse.clearJWT() {
    setCookie("Authorization", "", CookieOptions(maxAge = 0))
}