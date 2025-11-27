package sqli.adapters.db.impl

import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import sqli.adapters.db.Database
import sqli.adapters.db.entity.UserEntity
import sqli.common.security.hash
import sqli.common.security.verify
import sqli.domain.entity.User
import sqli.domain.repository.UserRepository

@Repository
open class UserRepositoryImpl(private val db: Database) : UserRepository {

    override fun save(user: User): User {
        val entity = UserEntity.fromDomain(user.copy(password = hash(user.password)))
        db.save(entity)
        return user.copy(id = entity.id)
    }

    override fun findById(userId: Int): User? = db.findById(UserEntity::class, userId)?.toDomain()


    override fun findByLogin(login: String): User? =
        db.select(
            UserEntity::class, "login = :login", mapOf("login" to login)
        ).firstOrNull()?.toDomain()


    override fun findByUsername(username: String): User? =
        db.select(
            UserEntity::class, "username = :username", mapOf("username" to username)
        ).firstOrNull()?.toDomain()


    override fun getUsers(): List<User> = db.select(UserEntity::class).map {
        it.toDomain()
    }


    override fun validateCredentials(login: String, password: String): Boolean =
        db.select(
            UserEntity::class, "login = :login", mapOf("login" to login)
        ).firstOrNull()?.toDomain()?.password?.let { verify(it, password) } ?: false


    override fun remove(userId: Int): Boolean = db.deleteById(UserEntity::class, userId)

    override fun updateUsername(userId: Int, username: String): Boolean =
        db.update(
            UserEntity::class,
            "username = :username",
            "id = :id",
            mapOf("username" to username, "id" to userId)
        ) > 0


    override fun updateAlias(userId: Int, alias: String): Boolean =
        db.update(
            UserEntity::class,
            "alias = :alias",
            "id = :id",
            mapOf("alias" to alias, "id" to userId)
        ) > 0

    @Transactional
    override fun updateContact(userId: Int, username: String, alias: String) {
        val usernameUpdated = updateUsername(userId, username)
        val aliasUpdated = updateAlias(userId, alias)
        if (!usernameUpdated || !aliasUpdated) throw RuntimeException("Failed to update user contact")
    }
}