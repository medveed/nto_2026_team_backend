package ru.nto.team.common.validation

import ru.nto.team.common.error.InvalidStatusException
import ru.nto.team.domain.RequestStatus

object RequestStatusParser {

    fun parseFilter(raw: String?): RequestStatus? {
        if (raw == null) return null
        return RequestStatus.entries.firstOrNull { it.name == raw } ?: throw InvalidStatusException()
    }
}
