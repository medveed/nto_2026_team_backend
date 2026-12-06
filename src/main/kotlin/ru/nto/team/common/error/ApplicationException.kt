
package ru.nto.team.common.error

import org.springframework.http.HttpStatus

sealed class ApplicationException(
    val status: HttpStatus,
    val errorMessage: String,
) : RuntimeException(errorMessage)

class InvalidCodeFormatException : ApplicationException(
    HttpStatus.BAD_REQUEST, "Invalid code format")

class StaffNotFoundException : ApplicationException(
    HttpStatus.UNAUTHORIZED, "Unauthorized")

class InvalidStatusException : ApplicationException(
    HttpStatus.BAD_REQUEST, "Invalid status")

class RequestNotFoundException : ApplicationException(
    HttpStatus.NOT_FOUND, "Request not found")

class DuplicateRequestException : ApplicationException(
    HttpStatus.CONFLICT, "Duplicate request")

class InvalidStatusTransitionException : ApplicationException(
    HttpStatus.CONFLICT, "Invalid status transition")

class ValidationFailedException(
    val fieldErrors: Map<String, String>,
) : RuntimeException("Validation failed")