package ru.nto.team.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.nto.team.CreateRequestBody
import ru.nto.team.DecisionBody
import ru.nto.team.common.error.DuplicateRequestException
import ru.nto.team.common.error.InvalidStatusTransitionException
import ru.nto.team.common.error.RequestNotFoundException
import ru.nto.team.common.validation.RequestStatusParser
import ru.nto.team.common.validation.RequestValidation
import ru.nto.team.domain.PassRequest
import ru.nto.team.domain.RequestStatus
import ru.nto.team.dto.response.RequestDetailsDto
import ru.nto.team.dto.response.RequestListDto
import ru.nto.team.dto.response.toDetailsDto
import ru.nto.team.dto.response.toListDto
import ru.nto.team.repository.PassRequestRepository
import java.time.Clock
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Service
class RequestService(
    private val staffService: StaffService,
    private val requests: PassRequestRepository,
    private val clock: Clock,
) {

    @Transactional(readOnly = true)
    fun list(code: String, status: String?): List<RequestListDto> {
        val host = staffService.requireStaff(code)
        val filter = RequestStatusParser.parseFilter(status)
        val found = if (filter == null) {
            requests.findByHostIdOrderByValidFromAscIdAsc(host.id!!)
        } else {
            requests.findByHostIdAndStatusOrderByValidFromAscIdAsc(host.id!!, filter)
        }
        return found.map { it.toListDto() }
    }

    @Transactional(readOnly = true)
    fun details(code: String, id: Long): RequestDetailsDto {
        val host = staffService.requireStaff(code)
        val request = requests.findByHostIdAndId(host.id!!, id) ?: throw RequestNotFoundException()
        return request.toDetailsDto()
    }

    @Transactional
    fun create(code: String, body: CreateRequestBody): RequestDetailsDto {
        val host = staffService.requireStaff(code)
        val now = LocalDateTime.now(clock)
        val data = RequestValidation.validateCreate(body, now)

        val duplicate = requests.existsOverlapping(
            hostId = host.id!!,
            phone = data.phone,
            statuses = listOf(RequestStatus.PENDING, RequestStatus.APPROVED),
            validFrom = data.validFrom,
            validTo = data.validTo,
        )
        if (duplicate) {
            throw DuplicateRequestException()
        }

        val saved = requests.save(
            PassRequest(
                host = host,
                fullName = data.fullName,
                phone = data.phone,
                organization = data.organization,
                purpose = data.purpose,
                validFrom = data.validFrom,
                validTo = data.validTo,
                status = RequestStatus.PENDING,
                comment = null,
                createdAt = now.truncatedTo(ChronoUnit.SECONDS),
                updatedAt = now.truncatedTo(ChronoUnit.SECONDS),
            )
        )
        return saved.toDetailsDto()
    }

    @Transactional
    fun cancel(code: String, id: Long): RequestDetailsDto {
        val host = staffService.requireStaff(code)
        val request = requests.findByHostIdAndId(host.id!!, id) ?: throw RequestNotFoundException()
        if (request.status != RequestStatus.PENDING) {
            throw InvalidStatusTransitionException()
        }
        request.status = RequestStatus.CANCELLED
        request.updatedAt = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS)
        return request.toDetailsDto()
    }

    @Transactional
    fun decide(id: Long, body: DecisionBody): RequestDetailsDto {
        val request = requests.findById(id).orElseThrow { RequestNotFoundException() }
        val decision = RequestValidation.parseDecision(body)
        if (request.status != RequestStatus.PENDING) {
            throw InvalidStatusTransitionException()
        }
        request.status = decision.status
        request.comment = decision.comment
        request.updatedAt = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS)
        return request.toDetailsDto()
    }
}
