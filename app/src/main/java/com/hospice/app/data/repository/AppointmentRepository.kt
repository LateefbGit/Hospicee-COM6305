package com.hospice.app.data.repository

import com.hospice.app.data.ConflictDetector
import com.hospice.app.data.dao.AppointmentRow
import com.hospice.app.data.dao.StaffRow
import com.hospice.app.data.database.AppDatabase
import com.hospice.app.data.entities.AppointmentEntity
import com.hospice.app.data.entities.AppointmentStatus
import com.hospice.app.data.entities.RoleName
import com.hospice.app.security.AccessControl
import com.hospice.app.security.Permission
import com.hospice.app.security.Validators
import com.hospice.app.util.TimeUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import com.hospice.app.security.audited

class AppointmentRepository(private val db: AppDatabase) {

    fun upcoming(): Flow<List<AppointmentRow>> = flow {
        AccessControl.require(Permission.VIEW_APPOINTMENTS)
        emitAll(db.appointmentDao().upcoming(System.currentTimeMillis()))
    }.catch { emit(emptyList()) }

    fun forPatient(patientId: Long): Flow<List<AppointmentRow>> = flow {
        AccessControl.require(Permission.VIEW_APPOINTMENTS)
        emitAll(db.appointmentDao().forPatient(patientId))
    }.catch { emit(emptyList()) }

    suspend fun get(id: Long): AppointmentEntity? {
        AccessControl.require(Permission.VIEW_APPOINTMENTS)
        return db.appointmentDao().byId(id)
    }

    suspend fun clinicians(): List<StaffRow> {
        AccessControl.require(Permission.MANAGE_APPOINTMENTS)
        return db.staffDao().activeWithRoles(listOf(RoleName.DOCTOR.name, RoleName.NURSE.name))
    }

    suspend fun schedule(a: AppointmentEntity): Result<Long> = runCatching {
        AccessControl.require(Permission.MANAGE_APPOINTMENTS)
        validate(a.copy(id = 0), isNew = true)
        db.appointmentDao().insert(a.copy(id = 0, statusId = AppointmentStatus.SCHEDULED.id))
    }.audited("APPOINTMENT_CREATE", "appointment").mapFailure()

    suspend fun update(a: AppointmentEntity): Result<Unit> = runCatching {
        AccessControl.require(Permission.MANAGE_APPOINTMENTS)
        val existing = db.appointmentDao().byId(a.id) ?: throw IllegalArgumentException("Appointment not found.")
        if (existing.statusId == AppointmentStatus.CANCELLED.id) throw IllegalArgumentException("A cancelled appointment cannot be changed.")
        validate(a, isNew = false)
        db.appointmentDao().update(a.copy(statusId = existing.statusId, createdAtMillis = existing.createdAtMillis))
    }.audited("APPOINTMENT_UPDATE", "appointment", a.id).mapFailure()

    suspend fun cancel(id: Long): Result<Unit> = runCatching {
        AccessControl.require(Permission.MANAGE_APPOINTMENTS)
        val existing = db.appointmentDao().byId(id) ?: throw IllegalArgumentException("Appointment not found.")
        db.appointmentDao().update(existing.copy(statusId = AppointmentStatus.CANCELLED.id))
    }.audited("APPOINTMENT_CANCEL", "appointment", id).mapFailure()

    /** Throws IllegalArgumentException with a user-safe message when the appointment is invalid or conflicts. */
    private suspend fun validate(a: AppointmentEntity, isNew: Boolean) {
        Validators.text(a.purpose, "Purpose", 200)?.let { throw IllegalArgumentException(it) }
        if (a.endMillis <= a.startMillis) throw IllegalArgumentException("End time must be after the start time.")
        if (a.startMillis < System.currentTimeMillis() - 60_000) throw IllegalArgumentException("Appointments must be in the future.")
        if (db.patientDao().byId(a.patientId) == null) throw IllegalArgumentException("Select a valid patient.")
        if (db.staffDao().byId(a.clinicianId) == null) throw IllegalArgumentException("Select a valid clinician.")

        val clash = ConflictDetector.findConflict(a.startMillis, a.endMillis, db.appointmentDao().activeForClinician(a.clinicianId), a.id)
        if (clash != null) {
            throw IllegalArgumentException(
                "Conflict: the clinician is already booked ${TimeUtil.timeOf(clash.startMillis)}-${TimeUtil.timeOf(clash.endMillis)} on ${TimeUtil.pretty(clash.startMillis)}."
            )
        }
        val patientClash = ConflictDetector.findConflict(a.startMillis, a.endMillis, db.appointmentDao().activeForPatient(a.patientId), a.id)
        if (patientClash != null) {
            throw IllegalArgumentException(
                "Conflict: the patient already has an appointment ${TimeUtil.timeOf(patientClash.startMillis)}-${TimeUtil.timeOf(patientClash.endMillis)} on ${TimeUtil.pretty(patientClash.startMillis)}."
            )
        }
    }
}
