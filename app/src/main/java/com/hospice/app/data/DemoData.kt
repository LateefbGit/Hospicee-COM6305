package com.hospice.app.data

import com.hospice.app.data.entities.PatientEntity
import com.hospice.app.data.entities.RoleName
import com.hospice.app.data.repository.AuthRepository
import com.hospice.app.data.repository.PatientRepository

/**
 * SYNTHETIC demonstration data, created only in debuggable builds.
 * No real person is represented; names, numbers and addresses are invented.
 */
object DemoData {
    const val DEMO_PASSWORD = "Demo#Passw0rd!"

    suspend fun seed(auth: AuthRepository, patients: PatientRepository, existingPatients: Int) {
        runCatching {
            auth.createAccountUnchecked("dr.patel", DEMO_PASSWORD, RoleName.DOCTOR, "Priya", "Patel", "Consultant", "dr.patel@example.invalid")
            auth.createAccountUnchecked("nurse.jones", DEMO_PASSWORD, RoleName.NURSE, "Sam", "Jones", "Clinical Nurse", "nurse.jones@example.invalid")
            auth.createAccountUnchecked("hca.brown", DEMO_PASSWORD, RoleName.HEALTHCARE_ASSISTANT, "Chris", "Brown", "Healthcare Assistant", "hca.brown@example.invalid")
            auth.createAccountUnchecked("reception.lee", DEMO_PASSWORD, RoleName.RECEPTIONIST, "Jo", "Lee", "Receptionist", "reception.lee@example.invalid")
        } // already seeded on later launches: unique usernames make this a no-op failure
        if (existingPatients > 0) return
        listOf(
            patient("P-1001", "Alan", "Example", "1941-03-14", "Male", "Team A"),
            patient("P-1002", "Beryl", "Sample", "1938-11-02", "Female", "Team A"),
            patient("P-1003", "Colin", "Testcase", "1950-07-23", "Male", "Team B"),
            patient("P-1004", "Dora", "Fictional", "1946-01-30", "Female", "Team B"),
            patient("P-1005", "Eli", "Placeholder", "1957-09-09", "Non-binary", "Team A")
        ).forEach { patients.insertUnchecked(it) }
    }

    private fun patient(no: String, first: String, last: String, dob: String, gender: String, team: String) = PatientEntity(
        patientNumber = no, firstName = first, surname = last, dateOfBirth = dob, gender = gender,
        phone = "07000 000 000", nextOfKinName = "Kin $last", nextOfKinPhone = "07000 111 111",
        admissionDate = "2026-11-01", careTeam = team
    )
}
