package com.hospice.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.hospice.app.data.dao.PatientDao
import com.hospice.app.data.dao.RoleDao
import com.hospice.app.data.dao.StaffDao
import com.hospice.app.data.dao.UserDao
import com.hospice.app.data.entities.PatientEntity
import com.hospice.app.data.entities.RoleEntity
import com.hospice.app.data.entities.StaffEntity
import com.hospice.app.data.entities.UserEntity

@Database(
    entities = [RoleEntity::class, UserEntity::class, StaffEntity::class, PatientEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun roleDao(): RoleDao
    abstract fun userDao(): UserDao
    abstract fun staffDao(): StaffDao
    abstract fun patientDao(): PatientDao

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
