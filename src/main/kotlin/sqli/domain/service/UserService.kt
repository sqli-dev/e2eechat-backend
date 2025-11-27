package sqli.domain.service

import sqli.domain.entity.User
import sqli.domain.repository.UserRepository


open class UserService(
    private val userRepository: UserRepository
) {

    fun findById(userId: Int): User? {
        return userRepository.findById(userId)
    }

}