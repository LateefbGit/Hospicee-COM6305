package com.hospice.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.hospice.app.data.dao.AppointmentDao
import com.hospice.app.data.dao.AuditDao
import com.hospice.app.data.dao.AppointmentStatusDao
import com.hospice.app.data.dao.CarePlanDao
import com.hospice.app.data.dao.CareRecordDao
import com.hospice.app.data.dao.CareTeamDao
import com.hospice.app.data.dao.ObservationDao
import com.hospice.app.data.dao.PatientDao
import com.hospice.app.data.dao.RoleDao
import com.hospice.app.data.dao.StaffDao
import com.hospice.app.data.dao.SymptomDao
import com.hospice.app.data.dao.UserDao
import com.hospice.app.data.dao.VisitDao
import com.hospice.app.data.entities.AppointmentEntity
import com.hospice.app.data.entities.AuditLogEntity
import com.hospice.app.data.entities.AppointmentStatusEntity
import com.hospice.app.data.entities.CarePlanEntity
import com.hospice.app.data.entities.CareRecordEntity
import com.hospice.app.data.entities.CareTeamAssignmentEntity
import com.hospice.app.data.entities.ObservationEntity
import com.hospice.app.data.entities.PatientEntity
import com.hospice.app.data.entities.RoleEntity
import com.hospice.app.data.entities.StaffEntity
import com.hospice.app.data.entities.StaffAssignmentEntity
import com.hospice.app.data.entities.SymptomEntity
import com.hospice.app.data.entities.UserEntity
import com.hospice.app.data.entities.VisitEntity

@Database(
    entities = [
        RoleEntity::class, UserEntity::class, StaffEntity::class, PatientEntity::class,
        AppointmentStatusEntity::class, AppointmentEntity::class, VisitEntity::class, StaffAssignmentEntity::class,
        CareTeamAssignmentEntity::class, CareRecordEntity::class, CarePlanEntity::class,
        SymptomEntity::class, ObservationEntity::class, AuditLogEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun roleDao(): RoleDao
    abstract fun userDao(): UserDao
    abstract fun staffDao(): StaffDao
    abstract fun patientDao(): PatientDao
    abstract fun appointmentStatusDao(): AppointmentStatusDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun visitDao(): VisitDao
    abstract fun careTeamDao(): CareTeamDao
    abstract fun careRecordDao(): CareRecordDao
    abstract fun carePlanDao(): CarePlanDao
    abstract fun symptomDao(): SymptomDao
    abstract fun observationDao(): ObservationDao
    abstract fun auditDao(): AuditDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, "hospice.db"
                )
                    // Development only: only synthetic data exists, so a destructive reset is acceptable.
                    // A production release would ship explicit Room migrations instead.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { instance = it }
            }
    }
}
