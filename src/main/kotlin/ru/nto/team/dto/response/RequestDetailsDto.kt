package ru.nto.team.dto.response

data class RequestDetailsDto(
    val id: Long,
    val fullName: String,
    val phone: String,
    val organization: String?,
    val purpose: String,
    val validFrom: String,
    val validTo: String,
    val status: String,
    val comment: String?,
    val createdAt: String,
    val updatedAt: String,
)