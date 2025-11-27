package sqli.domain.service

import sqli.common.isAlphanumeric
import sqli.common.isSHA512
import sqli.domain.repository.ChatRepository
import sqli.domain.BadRequestException
import sqli.domain.entity.User
import sqli.domain.repository.UserRepository


open class AuthService(
    private val userRepository: UserRepository,
    private val chatRepository: ChatRepository,
) {
    fun session(login: String, password: String): User {
        if (!login.isAlphanumeric() || login.length !in 3..24) throw BadRequestException("Login syntax is A-z0-9, length between 3 and 24")
        val user = userRepository.findByLogin(login)

        if (user == null) {
            if (!password.isSHA512()) throw BadRequestException("Password must be a SHA512 hash")
            return userRepository.save(
                User(
                    login = login,
                    password = password,
                    username = "",
                    alias = ""
                )
            )
        } else if (!userRepository.validateCredentials(login, password))
            throw BadRequestException("Bad credentials")

        return user
    }

    fun contact(user: User, username: String, alias: String?) {
        if (!username.isAlphanumeric() || username.length !in 3..16) throw BadRequestException("Username syntax is A-z0-9, length between 3 and 16")
        if (alias != null && (!alias.isAlphanumeric() || alias.length !in 3..16)) throw BadRequestException("Alias syntax is A-z0-9, length between 3 and 16")
        if (user.username.isNotEmpty()) throw BadRequestException("Username already set")
        if (userRepository.findByUsername(username) != null) throw BadRequestException("This username is already taken")

        userRepository.updateContact(user.id, username, alias ?: username)
    }

    fun alias(user: User, alias: String): Boolean {
        if (!alias.isAlphanumeric() || alias.length !in 3..16) throw BadRequestException("Alias syntax is A-z0-9, length between 3 and 16")

        return userRepository.updateAlias(user.id, alias)
    }

    fun deleteUser(login: String, password: String): String {
        val user = runCatching { userRepository.findByLogin(login) }.getOrNull()

        if (user == null || !userRepository.validateCredentials(login, password))
            throw BadRequestException("Bad credentials")

        val success = chatRepository.wipeCorrelations(user.id)

        return if (userRepository.remove(user.id) && success) "Account data wiped successfully" else throw Error("Database error, entity with given ID not found")
    }
}