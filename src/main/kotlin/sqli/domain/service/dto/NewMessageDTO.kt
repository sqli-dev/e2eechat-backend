package sqli.domain.service.dto

data class NewMessageDTO(
    val fromUsername: String,
    val toUsername: String,
    val message: String
)