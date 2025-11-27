package sqli.domain

class SessionNotFoundException(message: String) : RuntimeException(message)
class BadRequestException(message: String) : RuntimeException(message)