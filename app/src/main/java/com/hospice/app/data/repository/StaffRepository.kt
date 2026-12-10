package com.hospice.app.data.repository

import com.hospice.app.data.dao.StaffRow
import com.hospice.app.data.database.AppDatabase
import com.hospice.app.data.entities.RoleName
import com.hospice.app.security.AccessControl
import com.hospice.app.security.Permission
import com.hospice.app.security.Validators
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import com.hospice.app.security.audited

class StaffRepository(private val db: AppDatabase, private val auth: AuthRepository) {

    fun staff(): Flow<List<StaffRow>> = flow {
        AccessControl.require(Permission.MANAGE_STAFF)
        emitAll(db.staffDao().rows())
    }.catch { emit(emptyList()) }

    suspend fun createStaff(
        username: String, password: String, role: RoleName,
        first: String, last: String, title: String, email: String
    ): Result<Long> = runCatching {
        AccessControl.require(Permission.MANAGE_ACCOUNTS)
        val u = username.trim().lowercase()
        Validators.firstError(
            Validators.username(u), Validators.password(password),
            Validators.name(first, "First name"), Validators.name(last, "Surname"),
            Validators.text(title, "Job title", 60), Validators.email(email)
        )?.let { throw IllegalArgumentException(it) }
        if (db.userDao().byUsername(u) != null) throw IllegalArgumentException("That username is already taken.")
        auth.createAccountUnchecked(u, password, role, first.trim(), last.trim(), title.trim(), email.trim())
    }.audited("STAFF_ACCOUNT_CREATE", "staff").mapFailure()

    suspend fun setActive(userId: Long, active: Boolean): Result<Unit> = runCatching {
        val s = AccessControl.require(Permission.MANAGE_ACCOUNTS)
        if (s.userId == userId && !active) throw IllegalArgumentException("You cannot deactivate your own account.")
        val user = db.userDao().byId(userId) ?: throw IllegalArgumentException("Account not found.")
        db.userDao().update(user.copy(active = active, failedAttempts = 0, lockedUntilMillis = 0))
    }.audited(if (active) "STAFF_ACCOUNT_ACTIVATE" else "STAFF_ACCOUNT_DEACTIVATE", "user", userId).mapFailure()
}
