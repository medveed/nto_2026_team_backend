package ru.nto.team.common.validation

import ru.nto.team.CreateRequestBody
import ru.nto.team.DecisionBody
import ru.nto.team.common.error.ValidationFailedException
import ru.nto.team.domain.RequestStatus
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

object RequestValidation {

    private val DATE_FORMAT = DateTimeFormatter
        .ofPattern("uuuu-MM-dd'T'HH:mm:ss")
        .withResolverStyle(ResolverStyle.STRICT)
    private val PHONE = Regex("^\\+7\\d{10}$")

    data class Normalized(
        val fullName: String,
        val phone: String,
        val organization: String?,
        val purpose: String,
        val validFrom: LocalDateTime,
        val validTo: LocalDateTime,
    )

    data class Decision(
        val status: RequestStatus,
        val comment: String?,
    )

    fun validateCreate(body: CreateRequestBody, now: LocalDateTime): Normalized {
        val errors = linkedMapOf<String, String>()

        val fullName = body.fullName?.trim()
        val phone = body.phone?.trim()
        val organization = body.organization?.trim()
        val purpose = body.purpose?.trim()

        if (fullName == null || fullName.length !in 5..150) {
            errors["fullName"] = "must be between 5 and 150 characters"
        }
        if (phone == null || !PHONE.matches(phone)) {
            errors["phone"] = "must start with +7 and contain exactly 10 digits"
        }
        if (organization != null && organization.length > 150) {
            errors["organization"] = "must be at most 150 characters"
        }
        if (purpose == null || purpose.length !in 5..200) {
            errors["purpose"] = "must be between 5 and 200 characters"
        }

        val from = parseDate(body.validFrom?.trim(), errors, "validFrom")
        val to = parseDate(body.validTo?.trim(), errors, "validTo")

        if (from != null && from.isBefore(now)) {
            errors["validFrom"] = "must not be earlier than the current time"
        }
        if (from != null && to != null) {
            if (!to.isAfter(from)) {
                errors["validTo"] = "must be later than validFrom"
            } else if (to.toLocalDate() != from.toLocalDate()) {
                errors["validTo"] = "must be on the same day as validFrom"
            }
        }

        if (errors.isNotEmpty()) {
            throw ValidationFailedException(errors)
        }

        return Normalized(
            fullName = fullName!!,
            phone = phone!!,
            organization = organization?.ifEmpty { null },
            purpose = purpose!!,
            validFrom = from!!,
            validTo = to!!,
        )
    }

    fun parseDecision(body: DecisionBody): Decision {
        val errors = linkedMapOf<String, String>()

        val target = when (body.status?.trim()) {
            "APPROVED" -> RequestStatus.APPROVED
            "REJECTED" -> RequestStatus.REJECTED
            else -> null
        }
        if (target == null) {
            errors["status"] = "must be APPROVED or REJECTED"
        }

        var comment: String? = null
        if (target == RequestStatus.REJECTED) {
            val trimmed = body.comment?.trim()
            if (trimmed.isNullOrEmpty() || trimmed.length > 500) {
                errors["comment"] = "must be between 1 and 500 characters"
            } else {
                comment = trimmed
            }
        }

        if (errors.isNotEmpty()) {
            throw ValidationFailedException(errors)
        }

        return Decision(target!!, comment)
    }

    private fun parseDate(raw: String?, errors: MutableMap<String, String>, field: String): LocalDateTime? {
        if (raw == null) {
            errors[field] = "is required"
            return null
        }
        return try {
            LocalDateTime.parse(raw, DATE_FORMAT)
        } catch (_: DateTimeParseException) {
            errors[field] = "must be in yyyy-MM-dd'T'HH:mm:ss format"
            null
        }
    }
}
