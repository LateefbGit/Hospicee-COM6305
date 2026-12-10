package com.hospice.app.security

import com.hospice.app.data.entities.RoleName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class Session(val userId: Long, val username: String, val role: RoleName, val staffId: Long)

/** In-memory session only: nothing about the session is persisted to disk. */
object SessionManager {
    const val TIMEOUT_MS = 10 * 60 * 1000L
    private val _session = MutableStateFlow<Session?>(null)
    val session: StateFlow<Session?> = _session
    @Volatile private var lastActivity = 0L

    fun start(session: Session) { _session.value = session; touch() }
    fun touch() { lastActivity = System.currentTimeMillis() }
    fun end() { _session.value = null }

    /** Ends the session when idle for too long; returns true if still valid. */
    fun validate(now: Long = System.currentTimeMillis()): Boolean {
        if (_session.value == null) return false
        if (now - lastActivity > TIMEOUT_MS) { AuditLogger.log("SESSION_TIMEOUT"); end(); return false }
        return true
    }
}
