package com.hospice.app.security

import com.hospice.app.data.entities.PatientEntity
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeParseException

/** Pure input validation. Each function returns an error message, or null when the value is valid. */
object Validators {
    val GENDERS = listOf("Female", "Male", "Non-binary", "Prefer not to say")

    private val NAME = Regex("^[\\p{L}][\\p{L} '\\-]{0,49}$")
    private val PATIENT_NO = Regex("^[A-Z0-9\\-]{4,20}$")
    private val PHONE = Regex("^\\+?[0-9 ]{7,15}$")
    private val USERNAME = Regex("^[a-z0-9._]{3,30}$")
    private val EMAIL = Regex("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$")

    fun firstError(vararg errors: String?): String? = errors.firstOrNull { it != null }

    fun name(v: String, field: String): String? =
        if (NAME.matches(v.trim())) null else "$field must be 1-50 letters (spaces, ' and - allowed)."

    fun patientNumber(v: String): String? =
        if (PATIENT_NO.matches(v.trim().uppercase())) null
        else "Patient ID must be 4-20 characters: letters, digits or '-'."

    fun phone(v: String, field: String): String? =
        if (PHONE.matches(v.trim())) null else "$field must be 7-15 digits (optional leading +)."

    fun username(v: String): String? =
        if (USERNAME.matches(v.trim())) null else "Username must be 3-30 characters: a-z, 0-9, '.' or '_'."

    fun email(v: String): String? =
        if (v.length <= 100 && EMAIL.matches(v.trim())) null else "Enter a valid email address."

    fun date(v: String, field: String): String? =
        try { LocalDate.parse(v.trim()); null } catch (e: DateTimeParseException) { "$field must be a valid date (yyyy-MM-dd)." }

    fun time(v: String, field: String): String? =
        try { LocalTime.parse(v.trim()); null } catch (e: DateTimeParseException) { "$field must be a valid time (HH:mm)." }

    fun dateOfBirth(v: String): String? {
        date(v, "Date of birth")?.let { return it }
        val d = LocalDate.parse(v.trim())
        return when {
            d.isAfter(LocalDate.now()) -> "Date of birth cannot be in the future."
            d.isBefore(LocalDate.of(1900, 1, 1)) -> "Date of birth is not plausible."
            else -> null
        }
    }

    fun choice(v: String, options: List<String>, field: String): String? =
        if (v in options) null else "Select a $field."

    fun text(v: String, field: String, max: Int, required: Boolean = true): String? = when {
        required && v.isBlank() -> "$field is required."
        v.length > max -> "$field must be at most $max characters."
        else -> null
    }

    /** Password policy: >= 12 characters with upper, lower, digit and symbol. */
    fun password(v: String): String? = when {
        v.length < 12 -> "Password must be at least 12 characters."
        v.length > 128 -> "Password is too long."
        v.none { it.isUpperCase() } -> "Password needs an upper-case letter."
        v.none { it.isLowerCase() } -> "Password needs a lower-case letter."
        v.none { it.isDigit() } -> "Password needs a digit."
        v.all { it.isLetterOrDigit() } -> "Password needs a symbol."
        else -> null
    }

    fun patient(p: PatientEntity): String? = firstError(
        patientNumber(p.patientNumber),
        name(p.firstName, "First name"),
        name(p.surname, "Surname"),
        dateOfBirth(p.dateOfBirth),
        choice(p.gender, GENDERS, "gender"),
        phone(p.phone, "Phone"),
        name(p.nextOfKinName, "Next of kin name"),
        phone(p.nextOfKinPhone, "Next of kin phone"),
        date(p.admissionDate, "Admission date"),
        text(p.careTeam, "Care team", 50, required = false)
    )
}
