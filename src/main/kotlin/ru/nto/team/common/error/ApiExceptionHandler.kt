package ru.nto.team.common.error

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

data class ErrorResponse(val error: String)
data class ValidationErrorResponse(val errors: Map<String, String>)

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(ApplicationException::class)
    fun handle(e: ApplicationException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(e.status).body(ErrorResponse(e.message!!))

    @ExceptionHandler(ValidationFailedException::class)
    fun handleValidation(e: ValidationFailedException): ResponseEntity<ValidationErrorResponse> =
        ResponseEntity.badRequest().body(ValidationErrorResponse(e.fieldErrors))
}
