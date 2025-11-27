package sqli.adapters.api

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.reactive.resource.NoResourceFoundException
import org.springframework.web.server.MethodNotAllowedException
import sqli.domain.BadRequestException
import sqli.domain.SessionNotFoundException

@Suppress("unused")
@ControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(SessionNotFoundException::class)
    fun handleNotFound(ex: RuntimeException) =
        ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(mapOf("error" to (ex.message ?: "Session not found")))

    @ExceptionHandler(BadRequestException::class)
    fun handleBadRequest(ex: RuntimeException) =
        ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(mapOf("error" to (ex.message ?: "Bad request")))

    @ExceptionHandler(MethodNotAllowedException::class)
    fun handleMethodNotAllowed(ex: MethodNotAllowedException) =
        ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
            .body(mapOf("error" to "Method not allowed"))

    @ExceptionHandler(NoResourceFoundException::class)
    fun handleNoResource(ex: NoResourceFoundException) =
        ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(mapOf("error" to "Not found"))

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException) =
        ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(mapOf("error" to (ex.message ?: "Illegal argument")))

    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception): ResponseEntity<Map<String, String>> {
        ex.printStackTrace()
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(mapOf("error" to "System error. Contact administrator"))
    }
}