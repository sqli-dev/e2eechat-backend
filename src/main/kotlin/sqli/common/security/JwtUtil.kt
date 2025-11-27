package sqli.common.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import sqli.domain.entity.User
import sqli.domain.repository.UserRepository
import sqli.domain.service.UserService


object JwtUtil {
    private const val SECRET = "supersecret1128371273817238738222"
    val ALGORITHM: Algorithm = Algorithm.HMAC256(SECRET)
    val ISSUER: String = "sqli.ce2e"

    fun from(userId: Int): String {
        return JWT.create()
            .withSubject(userId.toString())
            .withIssuer(ISSUER)
            .sign(ALGORITHM)
    }

    fun parse(jwt: String, userService: UserService): User? {
        return try {
            val verifier = JWT.require(ALGORITHM)
                .withIssuer(ISSUER)
                .build()

            val decodedJWT = verifier.verify(jwt)
            val id = decodedJWT.subject.toInt()
            userService.findById(id)
        } catch (e: Exception) {
            null
        }
    }
}