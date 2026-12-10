package com.hospice.app.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Staff who are on a patient's care team (need-to-know basis for clinical data). */
@Entity(
    tableName = "care_team_assignments",
    foreignKeys = [
        ForeignKey(entity = PatientEntity::class, parentColumns = ["id"], childColumns = ["patientId"]),
        ForeignKey(entity = StaffEntity::class, parentColumns = ["id"], childColumns = ["staffId"])
    ],
    indices = [Index(value = ["patientId", "staffId"], unique = true), Index("staffId")]
)
data class CareTeamAssignmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val staffId: Long,
    val assignedAtMillis: Long = System.currentTimeMillis()
)

/** Clinical notes. [encryptedContent] holds AES-GCM ciphertext. */
@Entity(
    tableName = "care_records",
    foreignKeys = [
        ForeignKey(entity = PatientEntity::class, parentColumns = ["id"], childColumns = ["patientId"]),
        ForeignKey(entity = StaffEntity::class, parentColumns = ["id"], childColumns = ["authorStaffId"])
    ],
    indices = [Index("patientId"), Index("authorStaffId")]
)
data class CareRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val authorStaffId: Long,
    val recordType: String,
    val encryptedContent: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

/** Every care-plan change creates a new version, so the history of the plan is preserved. */
@Entity(
    tableName = "care_plans",
    foreignKeys = [
        ForeignKey(entity = PatientEntity::class, parentColumns = ["id"], childColumns = ["patientId"]),
        ForeignKey(entity = StaffEntity::class, parentColumns = ["id"], childColumns = ["updatedByStaffId"])
    ],
    indices = [Index(value = ["patientId", "version"], unique = true), Index("updatedByStaffId")]
)
data class CarePlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val version: Int,
    val encryptedPlan: String,
    val updatedByStaffId: Long,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "symptoms",
    foreignKeys = [
        ForeignKey(entity = PatientEntity::class, parentColumns = ["id"], childColumns = ["patientId"]),
        ForeignKey(entity = StaffEntity::class, parentColumns = ["id"], childColumns = ["recordedByStaffId"])
    ],
    indices = [Index("patientId"), Index("recordedByStaffId")]
)
data class SymptomEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val recordedByStaffId: Long,
    val encryptedDescription: String,
    val severity: Int,
    val recordedAtMillis: Long
)

@Entity(
    tableName = "observations",
    foreignKeys = [
        ForeignKey(entity = PatientEntity::class, parentColumns = ["id"], childColumns = ["patientId"]),
        ForeignKey(entity = StaffEntity::class, parentColumns = ["id"], childColumns = ["recordedByStaffId"])
    ],
    indices = [Index("patientId"), Index("recordedByStaffId")]
)
data class ObservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val recordedByStaffId: Long,
    val obsType: String,
    val encryptedValue: String,
    val recordedAtMillis: Long
)
