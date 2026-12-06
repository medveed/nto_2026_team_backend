package ru.nto.team.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import ru.nto.team.domain.PassRequest
import ru.nto.team.domain.RequestStatus
import java.time.LocalDateTime

interface PassRequestRepository : JpaRepository<PassRequest, Long> {
    fun findByHostIdOrderByValidFromAscIdAsc(hostId: Long): List<PassRequest>

    fun findByHostIdAndStatusOrderByValidFromAscIdAsc(
        hostId: Long, status: RequestStatus
    ): List<PassRequest>

    fun findByHostIdAndId(hostId: Long, id: Long): PassRequest?

    @Query(
        """
        select (count(r) > 0) from PassRequest r
        where r.host.id = :hostId
          and r.phone = :phone
          and r.status in :statuses
          and r.validFrom < :validTo
          and :validFrom < r.validTo
        """
    )
    fun existsOverlapping(
        @Param("hostId") hostId: Long,
        @Param("phone") phone: String,
        @Param("statuses") statuses: Collection<RequestStatus>,
        @Param("validFrom") validFrom: LocalDateTime,
        @Param("validTo") validTo: LocalDateTime,
    ): Boolean
}
