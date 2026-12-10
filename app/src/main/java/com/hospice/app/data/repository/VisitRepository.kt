package com.hospice.app.data.repository

import androidx.room.withTransaction
import com.hospice.app.data.dao.StaffRow
import com.hospice.app.data.dao.VisitRow
import com.hospice.app.data.database.AppDatabase
import com.hospice.app.data.entities.RoleName
import com.hospice.app.data.entities.StaffAssignmentEntity
import com.hospice.app.data.entities.VisitEntity
import com.hospice.app.data.entities.VisitStatus
import com.hospice.app.security.AccessControl
import com.hospice.app.security.Permission
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import com.hospice.app.security.audited

class VisitRepository(private val db: AppDatabase) {

    fun visits(): Flow<List<VisitRow>> = flow {
        AccessControl.require(Permission.VIEW_VISITS)
        emitAll(db.visitDao().all())
    }.catch { emit(emptyList()) }

    fun forPatient(patientId: Long): Flow<List<VisitRow>> = flow {
        AccessControl.require(Permission.VIEW_VISITS)
        emitAll(db.visitDao().forPatient(patientId))
    }.catch { emit(emptyList()) }

    suspend fun assignableStaff(): List<StaffRow> {
        AccessControl.require(Permission.MANAGE_VISITS)
        return db.staffDao().activeWithRoles(
            listOf(RoleName.DOCTOR.name, RoleName.NURSE.name, RoleName.HEALTHCARE_ASSISTANT.name)
        )
    }

    suspend fun record(patientId: Long, visitDateMillis: Long, status: VisitStatus, staffIds: List<Long>): Result<Long> = runCatching {
        AccessControl.require(Permission.MANAGE_VISITS)
        if (db.patientDao().byId(patientId) == null) throw IllegalArgumentException("Select a valid patient.")
        if (staffIds.isEmpty()) throw IllegalArgumentException("Assign at least one staff member.")
        if (staffIds.any { db.staffDao().byId(it) == null }) throw IllegalArgumentException("Select valid staff.")
        db.withTransaction {
            val visitId = db.visitDao().insert(VisitEntity(patientId = patientId, visitDateMillis = visitDateMillis, status = status.name))
            db.visitDao().insertAssignments(staffIds.distinct().map { StaffAssignmentEntity(visitId = visitId, staffId = it) })
            visitId
        }
    }.audited("VISIT_CREATE", "visit").mapFailure()

    suspend fun setStatus(visitId: Long, status: VisitStatus): Result<Unit> = runCatching {
        AccessControl.require(Permission.MANAGE_VISITS)
        db.visitDao().byId(visitId) ?: throw IllegalArgumentException("Visit not found.")
        db.visitDao().setStatus(visitId, status.name)
    }.audited("VISIT_STATUS_CHANGE", "visit", visitId).mapFailure()
}
