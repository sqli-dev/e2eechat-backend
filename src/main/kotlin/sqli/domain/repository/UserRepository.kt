package sqli.domain.repository

import sqli.domain.entity.User

interface UserRepository {
    fun save(user: User): User
    fun validateCredentials(login: String, password: String): Boolean

    fun getUsers(): List<User>
    fun findById(userId: Int): User?
    fun findByLogin(login: String): User?
    fun findByUsername(username: String): User?

    fun updateUsername(userId: Int, username: String): Boolean
    fun updateAlias(userId: Int, alias: String): Boolean
    fun updateContact(userId: Int, username: String, alias: String)

    fun remove(userId: Int): Boolean
}