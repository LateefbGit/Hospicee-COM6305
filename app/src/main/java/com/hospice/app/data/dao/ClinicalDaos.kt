package com.hospice.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hospice.app.data.entities.CarePlanEntity
import com.hospice.app.data.entities.CareRecordEntity
import com.hospice.app.data.entities.CareTeamAssignmentEntity
import com.hospice.app.data.entities.ObservationEntity
import com.hospice.app.data.entities.PatientEntity
import com.hospice.app.data.entities.SymptomEntity
import kotlinx.coroutines.flow.Flow

private const val TEAM_SELECT =
    "SELECT s.id AS staffId, s.userId AS userId, s.firstName AS firstName, s.surname AS surname, " +
        "s.jobTitle AS jobTitle, s.email AS email, u.username AS username, r.name AS role, u.active AS active " +
        "FROM care_team_assignments c JOIN staff s ON s.id = c.staffId JOIN users u ON u.id = s.userId " +
        "JOIN roles r ON r.id = u.roleId "

@Dao
interface CareTeamDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(a: CareTeamAssignmentEntity): Long

    @Query("DELETE FROM care_team_assignments WHERE patientId = :patientId AND staffId = :staffId")
    suspend fun remove(patientId: Long, staffId: Long)

    @Query("SELECT COUNT(*) FROM care_team_assignments WHERE patientId = :patientId AND staffId = :staffId")
    suspend fun count(patientId: Long, staffId: Long): Int

    @Query(TEAM_SELECT + "WHERE c.patientId = :patientId ORDER BY s.surname, s.firstName")
    fun team(patientId: Long): Flow<List<StaffRow>>

    @Query(
        "SELECT p.* FROM patients p JOIN care_team_assignments c ON c.patientId = p.id " +
            "WHERE c.staffId = :staffId ORDER BY p.surname, p.firstName"
    )
    fun patientsFor(staffId: Long): Flow<List<PatientEntity>>
}

data class CareRecordRow(
    val id: Long,
    val recordType: String,
    val encryptedContent: String,
    val authorName: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Dao
interface CareRecordDao {
    @Insert suspend fun insert(r: CareRecordEntity): Long
    @Update suspend fun update(r: CareRecordEntity)

    @Query("SELECT * FROM care_records WHERE id = :id")
    suspend fun byId(id: Long): CareRecordEntity?

    @Query(
        "SELECT r.id AS id, r.recordType AS recordType, r.encryptedContent AS encryptedContent, " +
            "s.firstName || ' ' || s.surname AS authorName, r.createdAtMillis AS createdAtMillis, " +
            "r.updatedAtMillis AS updatedAtMillis FROM care_records r JOIN staff s ON s.id = r.authorStaffId " +
            "WHERE r.patientId = :patientId ORDER BY r.createdAtMillis DESC"
    )
    fun forPatient(patientId: Long): Flow<List<CareRecordRow>>
}

data class CarePlanRow(
    val id: Long,
    val version: Int,
    val encryptedPlan: String,
    val authorName: String,
    val updatedAtMillis: Long
)

@Dao
interface CarePlanDao {
    @Insert suspend fun insert(p: CarePlanEntity): Long

    @Query("SELECT MAX(version) FROM care_plans WHERE patientId = :patientId")
    suspend fun maxVersion(patientId: Long): Int?

    @Query(
        "SELECT c.id AS id, c.version AS version, c.encryptedPlan AS encryptedPlan, " +
            "s.firstName || ' ' || s.surname AS authorName, c.updatedAtMillis AS updatedAtMillis " +
            "FROM care_plans c JOIN staff s ON s.id = c.updatedByStaffId " +
            "WHERE c.patientId = :patientId ORDER BY c.version DESC"
    )
    fun forPatient(patientId: Long): Flow<List<CarePlanRow>>
}

data class SymptomRow(
    val id: Long,
    val encryptedDescription: String,
    val severity: Int,
    val authorName: String,
    val recordedAtMillis: Long
)

@Dao
interface SymptomDao {
    @Insert suspend fun insert(s: SymptomEntity): Long

    @Query(
        "SELECT y.id AS id, y.encryptedDescription AS encryptedDescription, y.severity AS severity, " +
            "s.firstName || ' ' || s.surname AS authorName, y.recordedAtMillis AS recordedAtMillis " +
            "FROM symptoms y JOIN staff s ON s.id = y.recordedByStaffId " +
            "WHERE y.patientId = :patientId ORDER BY y.recordedAtMillis DESC"
    )
    fun forPatient(patientId: Long): Flow<List<SymptomRow>>
}

data class ObservationRow(
    val id: Long,
    val obsType: String,
    val encryptedValue: String,
    val authorName: String,
    val recordedAtMillis: Long
)

@Dao
interface ObservationDao {
    @Insert suspend fun insert(o: ObservationEntity): Long

    @Query(
        "SELECT o.id AS id, o.obsType AS obsType, o.encryptedValue AS encryptedValue, " +
            "s.firstName || ' ' || s.surname AS authorName, o.recordedAtMillis AS recordedAtMillis " +
            "FROM observations o JOIN staff s ON s.id = o.recordedByStaffId " +
            "WHERE o.patientId = :patientId ORDER BY o.recordedAtMillis DESC"
    )
    fun forPatient(patientId: Long): Flow<List<ObservationRow>>
}
