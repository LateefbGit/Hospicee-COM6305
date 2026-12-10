package com.hospice.app.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Application roles (least-privilege RBAC). */
enum class RoleName(val label: String) {
    ADMINISTRATOR("Administrator"),
    DOCTOR("Doctor/Clinician"),
    NURSE("Nurse"),
    HEALTHCARE_ASSISTANT("Healthcare Assistant"),
    RECEPTIONIST("Receptionist")
}

@Entity(tableName = "roles", indices = [Index(value = ["name"], unique = true)])
data class RoleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

/** Authentication record. Only a salted password hash is ever stored. */
@Entity(
    tableName = "users",
    foreignKeys = [ForeignKey(RoleEntity::class, ["id"], ["roleId"])],
    indices = [Index(value = ["username"], unique = true), Index("roleId")]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val passwordHash: String,
    val salt: String,
    val roleId: Long,
    val active: Boolean = true,
    val failedAttempts: Int = 0,
    val lockedUntilMillis: Long = 0
)

@Entity(
    tableName = "staff",
    foreignKeys = [ForeignKey(UserEntity::class, ["id"], ["userId"])],
    indices = [Index("userId")]
)
data class StaffEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val firstName: String,
    val surname: String,
    val jobTitle: String,
    val email: String
)

@Entity(tableName = "patients", indices = [Index(value = ["patientNumber"], unique = true)])
data class PatientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientNumber: String,
    val firstName: String,
    val surname: String,
    val dateOfBirth: String,
    val gender: String,
    val phone: String,
    val nextOfKinName: String,
    val nextOfKinPhone: String,
    val admissionDate: String,
    val careTeam: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val fullName: String get() = "$firstName $surname"
}
