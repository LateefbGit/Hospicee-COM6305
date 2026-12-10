package com.hospice.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.hospice.app.data.entities.AuditLogEntity
import kotlinx.coroutines.flow.Flow

/** Insert and read only: the DAO exposes no update or delete, keeping the trail append-only. */
@Dao
interface AuditDao {
    @Insert suspend fun insert(entry: AuditLogEntity): Long

    @Query("SELECT * FROM audit_log ORDER BY timestampMillis DESC, id DESC LIMIT :limit")
    fun recent(limit: Int): Flow<List<AuditLogEntity>>
}
