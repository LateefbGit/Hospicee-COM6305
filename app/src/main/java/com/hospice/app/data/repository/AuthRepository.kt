package com.hospice.app.data.repository

import com.hospice.app.data.database.AppDatabase
import com.hospice.app.data.entities.RoleEntity
import com.hospice.app.data.entities.RoleName
import com.hospice.app.data.entities.StaffEntity
import com.hospice.app.data.entities.UserEntity
import com.hospice.app.security.AccessControl
import com.hospice.app.security.AuditLogger
import com.hospice.app.security.PasswordHasher
import com.hospice.app.security.Session
import com.hospice.app.security.Validators
import com.hospice.app.security.audited

sealed interface LoginResult {
    data class Success(val session: Session) : LoginResult
    data class Locked(val secondsLeft: Long) : LoginResult
    /** Deliberately generic so the UI never reveals whether the username exists. */
    data object InvalidCredentials : LoginResult
}

class AuthRepository(private val db: AppDatabase) {
    private val maxAttempts = 5
    private val lockoutMs = 5 * 60 * 1000L

    /** Seeds the roles and ONE synthetic bootstrap administrator on first launch. */
    suspend fun seedIfEmpty() {
        RoleName.entries.forEach { db.roleDao().insert(RoleEntity(name = it.name)) }
        if (db.userDao().count() > 0) return
        createAccountUnchecked("admin", "Admin#2026demo", RoleName.ADMINISTRATOR, "Alex", "Admin", "System Administrator", "admin@example.invalid")
    }

    /** Creates a user + staff profile WITHOUT permission checks. Callers must authorise first. Returns the staff id. */
    suspend fun createAccountUnchecked(
        username: String, password: String, role: RoleName,
        first: String, last: String, title: String, email: String
    ): Long {
        val roleId = db.roleDao().byName(role.name)!!.id
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash(password.toCharArray(), salt)
        val userId = db.userDao().insert(UserEntity(username = username, passwordHash = hash, salt = salt, roleId = roleId))
        return db.staffDao().insert(
            StaffEntity(userId = userId, firstName = first, surname = last, jobTitle = title, email = email)
        )
    }

    suspend fun login(username: String, password: CharArray): LoginResult {
        val user = db.userDao().byUsername(username.trim().lowercase())
        val now = System.currentTimeMillis()
        if (user == null || !user.active) {
            // Equalise timing for unknown users so response time does not reveal valid usernames.
            PasswordHasher.hash(password, PasswordHasher.newSalt())
            // The attempted username is NOT recorded: users sometimes type a password into this field.
            AuditLogger.log("LOGIN_FAILURE", "user", null, "FAILURE", actor = "unknown")
            return LoginResult.InvalidCredentials
        }
        if (user.lockedUntilMillis > now) {
            AuditLogger.log("LOGIN_BLOCKED_LOCKED", "user", user.id, "DENIED", actor = user.username)
            return LoginResult.Locked((user.lockedUntilMillis - now) / 1000)
        }

        return if (PasswordHasher.verify(password, user.salt, user.passwordHash)) {
            db.userDao().update(user.copy(failedAttempts = 0, lockedUntilMillis = 0))
            val role = RoleName.valueOf(db.roleDao().byId(user.roleId)!!.name)
            val staffId = db.staffDao().byUserId(user.id)?.id ?: 0L
            AuditLogger.log("LOGIN_SUCCESS", "user", user.id, actor = user.username)
            LoginResult.Success(Session(user.id, user.username, role, staffId))
        } else {
            val attempts = user.failedAttempts + 1
            val lock = if (attempts >= maxAttempts) now + lockoutMs else 0L
            db.userDao().update(user.copy(failedAttempts = if (lock > 0) 0 else attempts, lockedUntilMillis = lock))
            AuditLogger.log(if (lock > 0) "LOGIN_FAILURE_ACCOUNT_LOCKED" else "LOGIN_FAILURE", "user", user.id, "FAILURE", actor = user.username)
            LoginResult.InvalidCredentials
        }
    }

    /** Self-service password change. Wrong "current password" attempts count towards the same lockout. */
    suspend fun changePassword(current: CharArray, newPassword: String): Result<Unit> = runCatching {
        val s = AccessControl.current()
        val user = db.userDao().byId(s.userId) ?: throw IllegalArgumentException("Account not found.")
        if (!PasswordHasher.verify(current, user.salt, user.passwordHash)) {
            val attempts = user.failedAttempts + 1
            val lock = if (attempts >= maxAttempts) System.currentTimeMillis() + lockoutMs else 0L
            db.userDao().update(user.copy(failedAttempts = if (lock > 0) 0 else attempts, lockedUntilMillis = lock))
            if (lock > 0) com.hospice.app.security.SessionManager.end()
            throw IllegalArgumentException("Current password is incorrect.")
        }
        Validators.password(newPassword)?.let { throw IllegalArgumentException(it) }
        if (newPassword == String(current)) throw IllegalArgumentException("Choose a password different from the current one.")
        val salt = PasswordHasher.newSalt()
        db.userDao().update(
            user.copy(salt = salt, passwordHash = PasswordHasher.hash(newPassword.toCharArray(), salt), failedAttempts = 0, lockedUntilMillis = 0)
        )
        Unit
    }.audited("PASSWORD_CHANGE", "user").mapFailure()
}
