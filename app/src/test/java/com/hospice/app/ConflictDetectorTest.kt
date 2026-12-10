package com.hospice.app

import com.hospice.app.data.ConflictDetector
import com.hospice.app.data.entities.AppointmentEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConflictDetectorTest {
    private val h = 60 * 60 * 1000L
    private fun appt(id: Long, startH: Double, endH: Double) =
        AppointmentEntity(id = id, patientId = 1, clinicianId = 1, startMillis = (startH * h).toLong(), endMillis = (endH * h).toLong(), purpose = "x")

    @Test fun overlappingBookingIsDetected() {
        // existing 10:00-11:00, new 10:30-11:30
        assertTrue(ConflictDetector.overlaps((10.5 * h).toLong(), (11.5 * h).toLong(), 10 * h, 11 * h))
    }
    @Test fun backToBackIsAllowed() {
        assertFalse(ConflictDetector.overlaps(11 * h, 12 * h, 10 * h, 11 * h))
    }
    @Test fun containedBookingIsDetected() {
        assertTrue(ConflictDetector.overlaps((10.25 * h).toLong(), (10.75 * h).toLong(), 10 * h, 11 * h))
    }
    @Test fun separateBookingsDoNotConflict() {
        assertFalse(ConflictDetector.overlaps(13 * h, 14 * h, 10 * h, 11 * h))
    }
    @Test fun findConflictReturnsClashingAppointment() {
        val existing = listOf(appt(1, 10.0, 11.0), appt(2, 14.0, 15.0))
        val clash = ConflictDetector.findConflict((10.5 * h).toLong(), (11.5 * h).toLong(), existing)
        assertNotNull(clash); assertEquals(1L, clash!!.id)
    }
    @Test fun editingAnAppointmentDoesNotConflictWithItself() {
        val existing = listOf(appt(1, 10.0, 11.0))
        assertNull(ConflictDetector.findConflict((10.0 * h).toLong(), (11.0 * h).toLong(), existing, ignoreId = 1))
    }
}
