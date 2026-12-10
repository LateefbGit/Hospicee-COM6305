package com.hospice.app.data.repository

import com.hospice.app.data.dao.PatientDao
import com.hospice.app.data.entities.PatientEntity
import com.hospice.app.security.AccessControl
import com.hospice.app.security.CryptoManager
import com.hospice.app.security.Permission
import com.hospice.app.security.Validators
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import com.hospice.app.security.audited

/**
 * Contact details and next-of-kin fields are encrypted at rest (AES-GCM, Android Keystore key).
 * Name, ID and DOB stay in clear so that search and ordering work; see docs/security-design.md.
 */
class PatientRepository(private val dao: PatientDao) {

    fun patients(query: String = ""): Flow<List<PatientEntity>> = flow {
        AccessControl.require(Permission.VIEW_PATIENT_DEMOGRAPHICS)
        emitAll((if (query.isBlank()) dao.all() else dao.search(query.trim())).map { list -> list.map(::decrypt) })
    }.catch { emit(emptyList()) }

    suspend fun get(id: Long): PatientEntity? {
        AccessControl.require(Permission.VIEW_PATIENT_DEMOGRAPHICS)
        return dao.byId(id)?.let(::decrypt)
    }

    /** Registers a patient. Returns a user-safe error message on failure. */
    suspend fun register(input: PatientEntity): Result<Long> = runCatching {
        AccessControl.require(Permission.REGISTER_PATIENT)
        val p = normalise(input.copy(id = 0))
        Validators.patient(p)?.let { throw IllegalArgumentException(it) }
        if (dao.byNumber(p.patientNumber) != null) throw IllegalArgumentException("A patient with this ID already exists.")
        dao.insert(encrypt(p))
    }.audited("PATIENT_CREATE", "patient").mapFailure()

    suspend fun update(input: PatientEntity): Result<Unit> = runCatching {
        AccessControl.require(Permission.REGISTER_PATIENT)
        val p = normalise(input)
        Validators.patient(p)?.let { throw IllegalArgumentException(it) }
        val clash = dao.byNumber(p.patientNumber)
        if (clash != null && clash.id != p.id) throw IllegalArgumentException("A patient with this ID already exists.")
        dao.update(encrypt(p))
    }.audited("PATIENT_UPDATE", "patient", input.id).mapFailure()

    /** Used only by the demo-data seeder (no session exists at that point). */
    internal suspend fun insertUnchecked(p: PatientEntity): Long = dao.insert(encrypt(normalise(p)))

    private fun encrypt(p: PatientEntity) = p.copy(
        phone = CryptoManager.encrypt(p.phone),
        nextOfKinName = CryptoManager.encrypt(p.nextOfKinName),
        nextOfKinPhone = CryptoManager.encrypt(p.nextOfKinPhone)
    )

    private fun decrypt(p: PatientEntity) = p.copy(
        phone = CryptoManager.decrypt(p.phone),
        nextOfKinName = CryptoManager.decrypt(p.nextOfKinName),
        nextOfKinPhone = CryptoManager.decrypt(p.nextOfKinPhone)
    )

    private fun normalise(p: PatientEntity) = p.copy(
        patientNumber = p.patientNumber.trim().uppercase(),
        firstName = p.firstName.trim(), surname = p.surname.trim(),
        dateOfBirth = p.dateOfBirth.trim(), phone = p.phone.trim(),
        nextOfKinName = p.nextOfKinName.trim(), nextOfKinPhone = p.nextOfKinPhone.trim(),
        admissionDate = p.admissionDate.trim(), careTeam = p.careTeam.trim()
    )
}

/**
 * Converts any failure into a user-safe message. Internal exception text (which could contain
 * SQL or data) is never shown to the user.
 */
fun <T> Result<T>.mapFailure(): Result<T> = recoverCatching { e ->
    throw when (e) {
        is IllegalArgumentException -> e
        is SecurityException -> e
        else -> IllegalStateException("Something went wrong. Please try again.")
    }
}
