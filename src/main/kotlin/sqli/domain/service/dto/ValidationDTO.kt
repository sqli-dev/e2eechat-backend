package sqli.domain.service.dto

data class ValidationRequestDTO(
    val fromUsername: String,
    val hint: String
)

data class ValidationResultDTO(
    val success: Boolean
)
