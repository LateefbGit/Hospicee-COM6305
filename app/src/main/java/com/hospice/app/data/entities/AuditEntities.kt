package com.hospice.app.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Append-only audit trail. Deliberately contains NO passwords, tokens or clinical content:
 * only who did what to which record (by id) and with what outcome.
 */
@Entity(tableName = "audit_log", indices = [Index("timestampMillis")])
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val actor: String,
    val action: String,
    val targetType: String?,
    val targetId: Long?,
    val outcome: String
)
