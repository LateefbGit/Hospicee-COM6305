package com.hospice.app.data.repository

import com.hospice.app.data.dao.AuditDao
import com.hospice.app.data.entities.AuditLogEntity
import com.hospice.app.security.AccessControl
import com.hospice.app.security.AuditLogger
import com.hospice.app.security.Permission
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

class AuditRepository(private val dao: AuditDao) {
    fun recent(limit: Int = 300): Flow<List<AuditLogEntity>> = flow {
        AccessControl.require(Permission.VIEW_AUDIT_LOG)
        AuditLogger.log("AUDIT_LOG_VIEW")
        emitAll(dao.recent(limit))
    }.catch { emit(emptyList()) }
}
