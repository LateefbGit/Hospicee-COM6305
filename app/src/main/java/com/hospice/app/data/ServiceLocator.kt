package com.hospice.app.data

import android.content.Context
import android.content.pm.ApplicationInfo
import com.hospice.app.data.database.AppDatabase
import com.hospice.app.data.repository.AuthRepository
import com.hospice.app.data.repository.PatientRepository
import com.hospice.app.data.repository.StaffRepository

/** Minimal dependency container (keeps the project free of DI-framework complexity). */
object ServiceLocator {
    private lateinit var db: AppDatabase
    private var debuggable = false

    lateinit var auth: AuthRepository; private set
    lateinit var patients: PatientRepository; private set
    lateinit var staff: StaffRepository; private set

    fun init(context: Context) {
        if (::db.isInitialized) return
        db = AppDatabase.get(context)
        debuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        auth = AuthRepository(db)
        patients = PatientRepository(db.patientDao())
        staff = StaffRepository(db, auth)
    }

    /** First-run bootstrap: roles + admin always; synthetic demo users/patients in debug builds only. */
    suspend fun bootstrap() {
        auth.seedIfEmpty()
        if (debuggable) DemoData.seed(auth, patients, db.patientDao().count())
    }
}
