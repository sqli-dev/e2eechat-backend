package sqli.domain.entity

data class User(
    val id: Int = 0,
    val login: String,
    val password: String,
    val username: String,
    val alias: String? = null
)