package ru.nto.team.dto.response

import ru.nto.team.domain.PassRequest
import java.time.format.DateTimeFormatter

private val DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

fun PassRequest.toListDto() = RequestListDto(
    id = id!!,
    fullName = fullName,
    validFrom = validFrom.format(DATE_FORMAT),
    validTo = validTo.format(DATE_FORMAT),
    status = status.name,
)

fun PassRequest.toDetailsDto() = RequestDetailsDto(
    id = id!!,
    fullName = fullName,
    phone = phone,
    organization = organization,
    purpose = purpose,
    validFrom = validFrom.format(DATE_FORMAT),
    validTo = validTo.format(DATE_FORMAT),
    status = status.name,
    comment = comment,
    createdAt = createdAt.format(DATE_FORMAT),
    updatedAt = updatedAt.format(DATE_FORMAT),
)
