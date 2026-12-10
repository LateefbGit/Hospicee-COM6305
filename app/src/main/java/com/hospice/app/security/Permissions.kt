package com.hospice.app.security

import com.hospice.app.data.entities.RoleName

/** Fine-grained permissions granted to roles (least privilege / need-to-know). */
enum class Permission {
    MANAGE_STAFF, MANAGE_ACCOUNTS,
    REGISTER_PATIENT, VIEW_PATIENT_DEMOGRAPHICS,
    VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS,
    VIEW_VISITS, MANAGE_VISITS,
    VIEW_CLINICAL_RECORDS, WRITE_CLINICAL_RECORDS, RECORD_OBSERVATIONS,
    ASSIGN_CARE_TEAM, VIEW_AUDIT_LOG
}

object Rbac {
    private val matrix: Map<RoleName, Set<Permission>> = mapOf(
        RoleName.ADMINISTRATOR to setOf(
            Permission.MANAGE_STAFF, Permission.MANAGE_ACCOUNTS, Permission.ASSIGN_CARE_TEAM, Permission.VIEW_AUDIT_LOG
        ),
        RoleName.DOCTOR to setOf(
            Permission.VIEW_PATIENT_DEMOGRAPHICS,
            Permission.VIEW_APPOINTMENTS, Permission.MANAGE_APPOINTMENTS,
            Permission.VIEW_VISITS, Permission.MANAGE_VISITS,
            Permission.VIEW_CLINICAL_RECORDS, Permission.WRITE_CLINICAL_RECORDS, Permission.RECORD_OBSERVATIONS,
            Permission.ASSIGN_CARE_TEAM
        ),
        RoleName.NURSE to setOf(
            Permission.VIEW_PATIENT_DEMOGRAPHICS,
            Permission.VIEW_APPOINTMENTS,
            Permission.VIEW_VISITS, Permission.MANAGE_VISITS,
            Permission.VIEW_CLINICAL_RECORDS, Permission.WRITE_CLINICAL_RECORDS, Permission.RECORD_OBSERVATIONS
        ),
        RoleName.HEALTHCARE_ASSISTANT to setOf(
            Permission.VIEW_PATIENT_DEMOGRAPHICS, Permission.VIEW_VISITS,
            Permission.VIEW_CLINICAL_RECORDS, Permission.RECORD_OBSERVATIONS
        ),
        RoleName.RECEPTIONIST to setOf(
            Permission.REGISTER_PATIENT, Permission.VIEW_PATIENT_DEMOGRAPHICS,
            Permission.VIEW_APPOINTMENTS, Permission.MANAGE_APPOINTMENTS
        )
    )

    fun can(role: RoleName, permission: Permission): Boolean = matrix[role]?.contains(permission) == true
}
