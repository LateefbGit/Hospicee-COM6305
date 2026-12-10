package com.hospice.app.data

import android.content.Context
import android.content.pm.ApplicationInfo
import com.hospice.app.data.database.AppDatabase
import com.hospice.app.data.entities.AppointmentStatus
import com.hospice.app.data.entities.AppointmentStatusEntity
import com.hospice.app.data.repository.AppointmentRepository
import com.hospice.app.data.repository.AuditRepository
import com.hospice.app.data.repository.AuthRepository
import com.hospice.app.data.repository.ClinicalRepository
import com.hospice.app.data.repository.PatientRepository
import com.hospice.app.data.repository.StaffRepository
import com.hospice.app.data.repository.VisitRepository
import com.hospice.app.security.AuditLogger

/** Minimal dependency container (keeps the project free of DI-framework complexity). */
object ServiceLocator {
    private lateinit var db: AppDatabase
    private var debuggable = false

    lateinit var auth: AuthRepository; private set
    lateinit var patients: PatientRepository; private set
    lateinit var staff: StaffRepository; private set
    lateinit var appointments: AppointmentRepository; private set
    lateinit var visits: VisitRepository; private set
    lateinit var clinical: ClinicalRepository; private set
    lateinit var audit: AuditRepository; private set

    fun init(context: Context) {
        if (::db.isInitialized) return
        db = AppDatabase.get(context)
        debuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        auth = AuthRepository(db)
        patients = PatientRepository(db.patientDao())
        staff = StaffRepository(db, auth)
        appointments = AppointmentRepository(db)
        visits = VisitRepository(db)
        clinical = ClinicalRepository(db)
        audit = AuditRepository(db.auditDao())
        AuditLogger.init(db.auditDao())
    }

    /** First-run bootstrap: roles + admin always; synthetic demo users/patients in debug builds only. */
    suspend fun bootstrap() {
        auth.seedIfEmpty()
        db.appointmentStatusDao().insertAll(AppointmentStatus.entries.map { AppointmentStatusEntity(it.id, it.name) })
        if (debuggable) DemoData.seed(auth, patients, clinical, db.patientDao().count())
    }
}
