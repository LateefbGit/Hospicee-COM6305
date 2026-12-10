package com.hospice.app

import com.hospice.app.data.entities.RoleName
import com.hospice.app.security.Permission
import com.hospice.app.security.Rbac
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RbacTest {
    @Test fun receptionistCannotReadClinicalRecords() {
        assertFalse(Rbac.can(RoleName.RECEPTIONIST, Permission.VIEW_CLINICAL_RECORDS))
        assertFalse(Rbac.can(RoleName.RECEPTIONIST, Permission.WRITE_CLINICAL_RECORDS))
    }
    @Test fun receptionistCanRegisterPatientsAndBook() {
        assertTrue(Rbac.can(RoleName.RECEPTIONIST, Permission.REGISTER_PATIENT))
        assertTrue(Rbac.can(RoleName.RECEPTIONIST, Permission.MANAGE_APPOINTMENTS))
    }
    @Test fun administratorHasNoRoutineClinicalAccess() {
        assertFalse(Rbac.can(RoleName.ADMINISTRATOR, Permission.VIEW_CLINICAL_RECORDS))
        assertTrue(Rbac.can(RoleName.ADMINISTRATOR, Permission.MANAGE_STAFF))
    }
    @Test fun nurseCanRecordObservationsButNotManageStaff() {
        assertTrue(Rbac.can(RoleName.NURSE, Permission.RECORD_OBSERVATIONS))
        assertFalse(Rbac.can(RoleName.NURSE, Permission.MANAGE_STAFF))
    }
    @Test fun assistantCannotWriteCareNotes() {
        assertTrue(Rbac.can(RoleName.HEALTHCARE_ASSISTANT, Permission.RECORD_OBSERVATIONS))
        assertFalse(Rbac.can(RoleName.HEALTHCARE_ASSISTANT, Permission.WRITE_CLINICAL_RECORDS))
    }
    @Test fun receptionistCannotAccessVisits() {
        assertFalse(Rbac.can(RoleName.RECEPTIONIST, Permission.VIEW_VISITS))
        assertFalse(Rbac.can(RoleName.RECEPTIONIST, Permission.MANAGE_VISITS))
    }
    @Test fun onlyReceptionistAndDoctorManageAppointments() {
        assertTrue(Rbac.can(RoleName.DOCTOR, Permission.MANAGE_APPOINTMENTS))
        assertFalse(Rbac.can(RoleName.NURSE, Permission.MANAGE_APPOINTMENTS))
        assertFalse(Rbac.can(RoleName.HEALTHCARE_ASSISTANT, Permission.VIEW_APPOINTMENTS))
    }
    @Test fun careTeamAssignmentIsLimitedToDoctorsAndAdministrators() {
        assertTrue(Rbac.can(RoleName.DOCTOR, Permission.ASSIGN_CARE_TEAM))
        assertTrue(Rbac.can(RoleName.ADMINISTRATOR, Permission.ASSIGN_CARE_TEAM))
        assertFalse(Rbac.can(RoleName.NURSE, Permission.ASSIGN_CARE_TEAM))
        assertFalse(Rbac.can(RoleName.RECEPTIONIST, Permission.ASSIGN_CARE_TEAM))
    }
}
