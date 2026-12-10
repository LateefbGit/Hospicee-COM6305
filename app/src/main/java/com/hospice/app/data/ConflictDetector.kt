package com.hospice.app.data

import com.hospice.app.data.entities.AppointmentEntity

/** Pure scheduling logic so that it can be unit-tested without a database. */
object ConflictDetector {
    /** Half-open interval overlap: back-to-back bookings (end == next start) are allowed. */
    fun overlaps(startA: Long, endA: Long, startB: Long, endB: Long): Boolean =
        startA < endB && endA > startB

    fun findConflict(
        candidateStart: Long,
        candidateEnd: Long,
        existing: List<AppointmentEntity>,
        ignoreId: Long = 0
    ): AppointmentEntity? = existing.firstOrNull {
        it.id != ignoreId && overlaps(candidateStart, candidateEnd, it.startMillis, it.endMillis)
    }
}
