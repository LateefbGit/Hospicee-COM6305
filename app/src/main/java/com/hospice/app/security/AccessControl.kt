package com.hospice.app.security

/**
 * Data-layer authorisation. Repositories call [require] before touching data, so permissions
 * are enforced even if the UI is bypassed or has a bug.
 */
object AccessControl {
    class Denied(message: String) : SecurityException(message)

    fun current(): Session {
        if (!SessionManager.validate()) throw Denied("Your session has expired. Please sign in again.")
        return SessionManager.session.value ?: throw Denied("Not signed in.")
    }

    fun require(permission: Permission): Session {
        val s = current()
        if (!Rbac.can(s.role, permission)) {
            AuditLogger.log("ACCESS_DENIED:${permission.name}", outcome = "DENIED")
            throw Denied("You do not have permission to do that.")
        }
        return s
    }

    fun can(permission: Permission): Boolean {
        val s = SessionManager.session.value ?: return false
        return Rbac.can(s.role, permission)
    }
}
