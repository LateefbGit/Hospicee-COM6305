package com.hospice.app.security

import com.hospice.app.data.dao.AuditDao
import com.hospice.app.data.entities.AuditLogEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Fire-and-forget audit writer. Callers pass only identifiers and an outcome:
 * never passwords, tokens or clinical text. A failure to audit never breaks the user's action.
 */
object AuditLogger {
    private var dao: AuditDao? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun init(dao: AuditDao) { this.dao = dao }

    fun log(
        action: String,
        targetType: String? = null,
        targetId: Long? = null,
        outcome: String = "SUCCESS",
        actor: String? = null
    ) {
        val d = dao ?: return
        // Capture the actor now: the session may have ended by the time the write runs.
        val who = actor ?: SessionManager.session.value?.username ?: "anonymous"
        val now = System.currentTimeMillis()
        scope.launch {
            runCatching {
                d.insert(AuditLogEntity(timestampMillis = now, actor = who, action = action, targetType = targetType, targetId = targetId, outcome = outcome))
            }
        }
    }
}

/**
 * Records the outcome of a repository operation without altering the result.
 * For create operations returning an id, the new id becomes the audit target.
 */
fun <T> Result<T>.audited(action: String, targetType: String?, targetId: Long? = null): Result<T> {
    val id = targetId ?: (getOrNull() as? Long)
    val outcome = when {
        isSuccess -> "SUCCESS"
        exceptionOrNull() is SecurityException -> "DENIED"
        else -> "FAILURE"
    }
    AuditLogger.log(action, targetType, id, outcome)
    return this
}
