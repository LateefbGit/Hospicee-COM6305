package com.hospice.app

import com.hospice.app.security.ObservationTypes
import com.hospice.app.security.Validators
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {
    @Test fun validNameAccepted() = assertNull(Validators.name("Mary-Jane O'Neil", "Name"))
    @Test fun nameWithDigitsRejected() = assertNotNull(Validators.name("Bob123", "Name"))
    @Test fun sqlInjectionNameRejected() = assertNotNull(Validators.name("Robert'); DROP TABLE patients;--", "Name"))
    @Test fun patientNumberRules() {
        assertNull(Validators.patientNumber("p-1001"))
        assertNotNull(Validators.patientNumber("1"))
        assertNotNull(Validators.patientNumber("P 1001; --"))
    }
    @Test fun phoneRules() {
        assertNull(Validators.phone("+44 7000 000000", "Phone"))
        assertNull(Validators.phone("07000 000 000", "Phone"))
        assertNotNull(Validators.phone("abc", "Phone"))
    }
    @Test fun dateRules() {
        assertNull(Validators.date("2026-02-28", "Date"))
        assertNotNull(Validators.date("2026-02-30", "Date"))
        assertNotNull(Validators.date("28/02/2026", "Date"))
    }
    @Test fun dateOfBirthCannotBeFuture() = assertNotNull(Validators.dateOfBirth("2999-01-01"))
    @Test fun passwordPolicy() {
        assertNull(Validators.password("Admin#2026demo"))
        assertNotNull(Validators.password("short1!A"))
        assertNotNull(Validators.password("alllowercase123!"))
        assertNotNull(Validators.password("NoSymbolsHere1234"))
    }
    @Test fun usernameRules() {
        assertNull(Validators.username("nurse.jones"))
        assertNotNull(Validators.username("Nurse Jones"))
    }
    @Test fun timeRules() {
        assertNull(Validators.time("09:30", "Time"))
        assertNotNull(Validators.time("25:61", "Time"))
    }
    @Test fun observationRanges() {
        assertNull(Validators.observation(ObservationTypes.TEMPERATURE, "36.8"))
        assertNotNull(Validators.observation(ObservationTypes.TEMPERATURE, "99"))
        assertNull(Validators.observation(ObservationTypes.BLOOD_PRESSURE, "120/80"))
        assertNotNull(Validators.observation(ObservationTypes.BLOOD_PRESSURE, "120-80"))
        assertNotNull(Validators.observation(ObservationTypes.PULSE, "abc"))
        assertNull(Validators.observation(ObservationTypes.PAIN, "7"))
        assertNotNull(Validators.observation("Made-up type", "1"))
    }
    @Test fun severityRange() {
        assertNull(Validators.severity(3))
        assertNotNull(Validators.severity(0))
        assertNotNull(Validators.severity(6))
    }
}
