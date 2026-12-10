package com.hospice.app.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class AppointmentStatus(val id: Long, val label: String) {
    SCHEDULED(1, "Scheduled"),
    CANCELLED(2, "Cancelled"),
    COMPLETED(3, "Completed")
}

enum class VisitStatus(val label: String) {
    PLANNED("Planned"),
    COMPLETED("Completed"),
    MISSED("Missed")
}

/** Lookup table for appointment status. */
@Entity(tableName = "appointment_status")
data class AppointmentStatusEntity(@PrimaryKey val id: Long, val name: String)

@Entity(
    tableName = "appointments",
    foreignKeys = [
        ForeignKey(entity = PatientEntity::class, parentColumns = ["id"], childColumns = ["patientId"]),
        ForeignKey(entity = StaffEntity::class, parentColumns = ["id"], childColumns = ["clinicianId"]),
        ForeignKey(entity = AppointmentStatusEntity::class, parentColumns = ["id"], childColumns = ["statusId"])
    ],
    indices = [Index("patientId"), Index("clinicianId"), Index("statusId")]
)
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val clinicianId: Long,
    val startMillis: Long,
    val endMillis: Long,
    val purpose: String,
    val statusId: Long = AppointmentStatus.SCHEDULED.id,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "visits",
    foreignKeys = [ForeignKey(entity = PatientEntity::class, parentColumns = ["id"], childColumns = ["patientId"])],
    indices = [Index("patientId")]
)
data class VisitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val visitDateMillis: Long,
    val status: String = VisitStatus.PLANNED.name,
    val createdAtMillis: Long = System.currentTimeMillis()
)

/** Staff members assigned to a visit. */
@Entity(
    tableName = "staff_assignments",
    foreignKeys = [
        ForeignKey(entity = VisitEntity::class, parentColumns = ["id"], childColumns = ["visitId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = StaffEntity::class, parentColumns = ["id"], childColumns = ["staffId"])
    ],
    indices = [Index(value = ["visitId", "staffId"], unique = true), Index("staffId")]
)
data class StaffAssignmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val visitId: Long,
    val staffId: Long
)
