package sqli.adapters.db.entity

import jakarta.persistence.*
import lombok.*
import sqli.domain.entity.User

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Table(name = "users")
class UserEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int = 0,

    @Column(nullable = false)
    val username: String = "",

    @Column(nullable = true)
    val alias: String? = null,

    @Column(unique = true, nullable = false)
    val login: String = "",

    @Column(nullable = false)
    val password: String = ""
) {
    companion object {
        fun fromDomain(user: User): UserEntity {
            return UserEntity(
                login = user.login,
                password = user.password,
                username = user.username,
                alias = user.alias
            )
        }
    }

    fun toDomain(): User {
        return User(
            id = id,
            login = login,
            password = password,
            username = username,
            alias = alias
        )
    }
}