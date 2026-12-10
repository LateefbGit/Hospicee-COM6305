package com.hospice.app.data.repository

import com.hospice.app.data.dao.StaffRow
import com.hospice.app.data.database.AppDatabase
import com.hospice.app.data.entities.CarePlanEntity
import com.hospice.app.data.entities.CareRecordEntity
import com.hospice.app.data.entities.CareTeamAssignmentEntity
import com.hospice.app.data.entities.ObservationEntity
import com.hospice.app.data.entities.PatientEntity
import com.hospice.app.data.entities.RoleName
import com.hospice.app.data.entities.SymptomEntity
import com.hospice.app.security.AccessControl
import com.hospice.app.security.CryptoManager
import com.hospice.app.security.Permission
import com.hospice.app.security.Session
import com.hospice.app.security.Validators
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import com.hospice.app.security.audited

data class CareRecordView(val id: Long, val type: String, val content: String, val author: String, val createdAt: Long, val updatedAt: Long)
data class CarePlanView(val version: Int, val plan: String, val author: String, val updatedAt: Long)
data class SymptomView(val id: Long, val description: String, val severity: Int, val author: String, val recordedAt: Long)
data class ObservationView(val id: Long, val type: String, val value: String, val author: String, val recordedAt: Long)

/**
 * Clinical data access. Every call enforces BOTH:
 *  1. the role holds the permission (RBAC), and
 *  2. the signed-in staff member is on the patient's care team (need-to-know).
 * Free-text clinical content is encrypted at rest.
 */
class ClinicalRepository(private val db: AppDatabase) {

    private suspend fun requireAssigned(patientId: Long, permission: Permission): Session {
        val s = AccessControl.require(permission)
        if (db.careTeamDao().count(patientId, s.staffId) == 0) {
            throw AccessControl.Denied("You are not on this patient's care team.")
        }
        return s
    }

    suspend fun checkAccess(patientId: Long): Result<Unit> = runCatching {
        requireAssigned(patientId, Permission.VIEW_CLINICAL_RECORDS); Unit
    }.audited("CARE_RECORD_ACCESS", "patient", patientId).mapFailure()

    // ---------------- care records ----------------

    fun careRecords(patientId: Long): Flow<List<CareRecordView>> = flow {
        requireAssigned(patientId, Permission.VIEW_CLINICAL_RECORDS)
        emitAll(db.careRecordDao().forPatient(patientId).map { rows ->
            rows.map { CareRecordView(it.id, it.recordType, CryptoManager.decrypt(it.encryptedContent), it.authorName, it.createdAtMillis, it.updatedAtMillis) }
        })
    }.catch { emit(emptyList()) }

    suspend fun addCareRecord(patientId: Long, type: String, content: String): Result<Long> = runCatching {
        val s = requireAssigned(patientId, Permission.WRITE_CLINICAL_RECORDS)
        Validators.firstError(Validators.choice(type, Validators.RECORD_TYPES, "record type"), Validators.text(content, "Note", 2000))
            ?.let { throw IllegalArgumentException(it) }
        val now = System.currentTimeMillis()
        db.careRecordDao().insert(
            CareRecordEntity(patientId = patientId, authorStaffId = s.staffId, recordType = type,
                encryptedContent = CryptoManager.encrypt(content.trim()), createdAtMillis = now, updatedAtMillis = now)
        )
    }.audited("CARE_RECORD_CREATE", "care_record").mapFailure()

    suspend fun updateCareRecord(recordId: Long, content: String): Result<Unit> = runCatching {
        val record = db.careRecordDao().byId(recordId) ?: throw IllegalArgumentException("Record not found.")
        requireAssigned(record.patientId, Permission.WRITE_CLINICAL_RECORDS)
        Validators.text(content, "Note", 2000)?.let { throw IllegalArgumentException(it) }
        db.careRecordDao().update(
            record.copy(encryptedContent = CryptoManager.encrypt(content.trim()), updatedAtMillis = System.currentTimeMillis())
        )
    }.audited("CARE_RECORD_UPDATE", "care_record", recordId).mapFailure()

    // ---------------- care plan (versioned) ----------------

    fun carePlans(patientId: Long): Flow<List<CarePlanView>> = flow {
        requireAssigned(patientId, Permission.VIEW_CLINICAL_RECORDS)
        emitAll(db.carePlanDao().forPatient(patientId).map { rows ->
            rows.map { CarePlanView(it.version, CryptoManager.decrypt(it.encryptedPlan), it.authorName, it.updatedAtMillis) }
        })
    }.catch { emit(emptyList()) }

    suspend fun updateCarePlan(patientId: Long, plan: String): Result<Int> = runCatching {
        val s = requireAssigned(patientId, Permission.WRITE_CLINICAL_RECORDS)
        Validators.text(plan, "Care plan", 4000)?.let { throw IllegalArgumentException(it) }
        val version = (db.carePlanDao().maxVersion(patientId) ?: 0) + 1
        db.carePlanDao().insert(
            CarePlanEntity(patientId = patientId, version = version, encryptedPlan = CryptoManager.encrypt(plan.trim()),
                updatedByStaffId = s.staffId, updatedAtMillis = System.currentTimeMillis())
        )
        version
    }.audited("CARE_PLAN_UPDATE", "patient", patientId).mapFailure()

    // ---------------- symptoms ----------------

    fun symptoms(patientId: Long): Flow<List<SymptomView>> = flow {
        requireAssigned(patientId, Permission.VIEW_CLINICAL_RECORDS)
        emitAll(db.symptomDao().forPatient(patientId).map { rows ->
            rows.map { SymptomView(it.id, CryptoManager.decrypt(it.encryptedDescription), it.severity, it.authorName, it.recordedAtMillis) }
        })
    }.catch { emit(emptyList()) }

    suspend fun addSymptom(patientId: Long, description: String, severity: Int): Result<Long> = runCatching {
        val s = requireAssigned(patientId, Permission.RECORD_OBSERVATIONS)
        Validators.firstError(Validators.text(description, "Symptom description", 500), Validators.severity(severity))
            ?.let { throw IllegalArgumentException(it) }
        db.symptomDao().insert(
            SymptomEntity(patientId = patientId, recordedByStaffId = s.staffId,
                encryptedDescription = CryptoManager.encrypt(description.trim()), severity = severity,
                recordedAtMillis = System.currentTimeMillis())
        )
    }.audited("SYMPTOM_CREATE", "patient", patientId).mapFailure()

    // ---------------- observations ----------------

    fun observations(patientId: Long): Flow<List<ObservationView>> = flow {
        requireAssigned(patientId, Permission.VIEW_CLINICAL_RECORDS)
        emitAll(db.observationDao().forPatient(patientId).map { rows ->
            rows.map { ObservationView(it.id, it.obsType, CryptoManager.decrypt(it.encryptedValue), it.authorName, it.recordedAtMillis) }
        })
    }.catch { emit(emptyList()) }

    suspend fun addObservation(patientId: Long, type: String, value: String): Result<Long> = runCatching {
        val s = requireAssigned(patientId, Permission.RECORD_OBSERVATIONS)
        Validators.observation(type, value)?.let { throw IllegalArgumentException(it) }
        db.observationDao().insert(
            ObservationEntity(patientId = patientId, recordedByStaffId = s.staffId, obsType = type,
                encryptedValue = CryptoManager.encrypt(value.trim()), recordedAtMillis = System.currentTimeMillis())
        )
    }.audited("OBSERVATION_CREATE", "patient", patientId).mapFailure()

    // ---------------- care team ----------------

    fun careTeam(patientId: Long): Flow<List<StaffRow>> = flow {
        AccessControl.require(Permission.VIEW_PATIENT_DEMOGRAPHICS)
        emitAll(db.careTeamDao().team(patientId))
    }.catch { emit(emptyList()) }

    suspend fun assignableStaff(): List<StaffRow> {
        AccessControl.require(Permission.ASSIGN_CARE_TEAM)
        return db.staffDao().activeWithRoles(listOf(RoleName.DOCTOR.name, RoleName.NURSE.name, RoleName.HEALTHCARE_ASSISTANT.name))
    }

    suspend fun assign(patientId: Long, staffId: Long): Result<Unit> = runCatching {
        AccessControl.require(Permission.ASSIGN_CARE_TEAM)
        if (db.patientDao().byId(patientId) == null) throw IllegalArgumentException("Patient not found.")
        if (db.staffDao().byId(staffId) == null) throw IllegalArgumentException("Staff member not found.")
        db.careTeamDao().insert(CareTeamAssignmentEntity(patientId = patientId, staffId = staffId))
        Unit
    }.audited("CARE_TEAM_ASSIGN", "patient", patientId).mapFailure()

    suspend fun unassign(patientId: Long, staffId: Long): Result<Unit> = runCatching {
        AccessControl.require(Permission.ASSIGN_CARE_TEAM)
        db.careTeamDao().remove(patientId, staffId)
    }.audited("CARE_TEAM_UNASSIGN", "patient", patientId).mapFailure()

    /** Patients on the signed-in staff member's care list. */
    fun myPatients(): Flow<List<PatientEntity>> = flow {
        val s = AccessControl.require(Permission.VIEW_CLINICAL_RECORDS)
        emitAll(db.careTeamDao().patientsFor(s.staffId))
    }.catch { emit(emptyList()) }

    /** Demo-data seeding only (no session exists at that point). */
    internal suspend fun assignUnchecked(patientId: Long, staffId: Long) {
        db.careTeamDao().insert(CareTeamAssignmentEntity(patientId = patientId, staffId = staffId))
    }
}
