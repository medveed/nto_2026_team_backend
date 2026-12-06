package ru.nto.team.dto.response

data class RequestListDto(
    val id: Long,
    val fullName: String,
    val validFrom: String,
    val validTo: String,
    val status: String,
)