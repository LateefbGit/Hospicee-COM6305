package com.hospice.app.data.repository

import com.hospice.app.data.database.AppDatabase
import com.hospice.app.data.entities.RoleEntity
import com.hospice.app.data.entities.RoleName
import com.hospice.app.data.entities.StaffEntity
import com.hospice.app.data.entities.UserEntity
import com.hospice.app.security.PasswordHasher
import com.hospice.app.security.Session

sealed interface LoginResult {
    data class Success(val session: Session) : LoginResult
    data class Locked(val secondsLeft: Long) : LoginResult
    /** Deliberately generic so the UI never reveals whether the username exists. */
    data object InvalidCredentials : LoginResult
}

class AuthRepository(private val db: AppDatabase) {
    private val maxAttempts = 5
    private val lockoutMs = 5 * 60 * 1000L

    /** Seeds roles and one SYNTHETIC administrator account for first launch (demo only). */
    suspend fun seedIfEmpty() {
        RoleName.entries.forEach { db.roleDao().insert(RoleEntity(name = it.name)) }
        if (db.userDao().count() > 0) return
        seedUser("admin", "Admin#2026demo", RoleName.ADMINISTRATOR, "Alex", "Admin", "System Administrator")
    }

    suspend fun seedUser(
        username: String, password: String, role: RoleName,
        first: String, last: String, title: String
    ) {
        val roleId = db.roleDao().byName(role.name)!!.id
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash(password.toCharArray(), salt)
        val userId = db.userDao().insert(UserEntity(username = username, passwordHash = hash, salt = salt, roleId = roleId))
        db.staffDao().insert(
            StaffEntity(userId = userId, firstName = first, surname = last, jobTitle = title, email = "$username@example.invalid")
        )
    }

    suspend fun login(username: String, password: CharArray): LoginResult {
        val user = db.userDao().byUsername(username.trim())
        val now = System.currentTimeMillis()
        if (user == null || !user.active) {
            // Equalise timing for unknown users.
            PasswordHasher.hash(password, PasswordHasher.newSalt())
            return LoginResult.InvalidCredentials
        }
        if (user.lockedUntilMillis > now) return LoginResult.Locked((user.lockedUntilMillis - now) / 1000)

        return if (PasswordHasher.verify(password, user.salt, user.passwordHash)) {
            db.userDao().update(user.copy(failedAttempts = 0, lockedUntilMillis = 0))
            val role = RoleName.valueOf(db.roleDao().byId(user.roleId)!!.name)
            LoginResult.Success(Session(user.id, user.username, role))
        } else {
            val attempts = user.failedAttempts + 1
            val lock = if (attempts >= maxAttempts) now + lockoutMs else 0L
            db.userDao().update(user.copy(failedAttempts = if (lock > 0) 0 else attempts, lockedUntilMillis = lock))
            LoginResult.InvalidCredentials
        }
    }
}
