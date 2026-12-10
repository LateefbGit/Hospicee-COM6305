package com.hospice.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hospice.app.data.entities.AppointmentEntity
import com.hospice.app.data.entities.AppointmentStatusEntity
import com.hospice.app.data.entities.StaffAssignmentEntity
import com.hospice.app.data.entities.VisitEntity
import kotlinx.coroutines.flow.Flow

data class AppointmentRow(
    val id: Long,
    val patientId: Long,
    val patientName: String,
    val patientNumber: String,
    val clinicianId: Long,
    val clinicianName: String,
    val startMillis: Long,
    val endMillis: Long,
    val purpose: String,
    val statusId: Long
)

private const val APPT_SELECT =
    "SELECT a.id AS id, a.patientId AS patientId, p.firstName || ' ' || p.surname AS patientName, " +
        "p.patientNumber AS patientNumber, a.clinicianId AS clinicianId, " +
        "s.firstName || ' ' || s.surname AS clinicianName, a.startMillis AS startMillis, " +
        "a.endMillis AS endMillis, a.purpose AS purpose, a.statusId AS statusId " +
        "FROM appointments a JOIN patients p ON p.id = a.patientId JOIN staff s ON s.id = a.clinicianId "

@Dao
interface AppointmentStatusDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(statuses: List<AppointmentStatusEntity>)
}

@Dao
interface AppointmentDao {
    @Insert suspend fun insert(a: AppointmentEntity): Long
    @Update suspend fun update(a: AppointmentEntity)

    @Query("SELECT * FROM appointments WHERE id = :id")
    suspend fun byId(id: Long): AppointmentEntity?

    /** Non-cancelled appointments (status 2 = cancelled) used for conflict detection. */
    @Query("SELECT * FROM appointments WHERE clinicianId = :clinicianId AND statusId != 2")
    suspend fun activeForClinician(clinicianId: Long): List<AppointmentEntity>

    @Query("SELECT * FROM appointments WHERE patientId = :patientId AND statusId != 2")
    suspend fun activeForPatient(patientId: Long): List<AppointmentEntity>

    @Query(APPT_SELECT + "WHERE a.endMillis >= :from AND a.statusId != 2 ORDER BY a.startMillis")
    fun upcoming(from: Long): Flow<List<AppointmentRow>>

    @Query(APPT_SELECT + "WHERE a.patientId = :patientId ORDER BY a.startMillis DESC")
    fun forPatient(patientId: Long): Flow<List<AppointmentRow>>
}

data class VisitRow(
    val id: Long,
    val patientId: Long,
    val patientName: String,
    val patientNumber: String,
    val visitDateMillis: Long,
    val status: String,
    val staffNames: String?
)

private const val VISIT_SELECT =
    "SELECT v.id AS id, v.patientId AS patientId, p.firstName || ' ' || p.surname AS patientName, " +
        "p.patientNumber AS patientNumber, v.visitDateMillis AS visitDateMillis, v.status AS status, " +
        "(SELECT GROUP_CONCAT(st.firstName || ' ' || st.surname, ', ') FROM staff_assignments sa " +
        "JOIN staff st ON st.id = sa.staffId WHERE sa.visitId = v.id) AS staffNames " +
        "FROM visits v JOIN patients p ON p.id = v.patientId "

@Dao
interface VisitDao {
    @Insert suspend fun insert(v: VisitEntity): Long
    @Insert suspend fun insertAssignments(list: List<StaffAssignmentEntity>)

    @Query("SELECT * FROM visits WHERE id = :id")
    suspend fun byId(id: Long): VisitEntity?

    @Query("UPDATE visits SET status = :status WHERE id = :id")
    suspend fun setStatus(id: Long, status: String)

    @Query(VISIT_SELECT + "ORDER BY v.visitDateMillis DESC")
    fun all(): Flow<List<VisitRow>>

    @Query(VISIT_SELECT + "WHERE v.patientId = :patientId ORDER BY v.visitDateMillis DESC")
    fun forPatient(patientId: Long): Flow<List<VisitRow>>
}
