package com.hospice.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hospice.app.data.entities.PatientEntity
import com.hospice.app.data.entities.RoleEntity
import com.hospice.app.data.entities.StaffEntity
import com.hospice.app.data.entities.UserEntity
import kotlinx.coroutines.flow.Flow

// All queries are parameterised by Room, which prevents SQL injection.

@Dao
interface RoleDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(role: RoleEntity): Long

    @Query("SELECT * FROM roles WHERE id = :id")
    suspend fun byId(id: Long): RoleEntity?

    @Query("SELECT * FROM roles WHERE name = :name")
    suspend fun byName(name: String): RoleEntity?
}

@Dao
interface UserDao {
    @Insert suspend fun insert(user: UserEntity): Long
    @Update suspend fun update(user: UserEntity)

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun byUsername(username: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int
}

@Dao
interface StaffDao {
    @Insert suspend fun insert(staff: StaffEntity): Long

    @Query("SELECT * FROM staff WHERE userId = :userId LIMIT 1")
    suspend fun byUserId(userId: Long): StaffEntity?

    @Query("SELECT * FROM staff ORDER BY surname")
    fun all(): Flow<List<StaffEntity>>
}

@Dao
interface PatientDao {
    @Insert suspend fun insert(patient: PatientEntity): Long
    @Update suspend fun update(patient: PatientEntity)

    @Query("SELECT * FROM patients ORDER BY surname, firstName")
    fun all(): Flow<List<PatientEntity>>

    @Query(
        "SELECT * FROM patients WHERE firstName LIKE '%' || :q || '%' " +
            "OR surname LIKE '%' || :q || '%' OR patientNumber LIKE '%' || :q || '%' " +
            "ORDER BY surname, firstName"
    )
    fun search(q: String): Flow<List<PatientEntity>>

    @Query("SELECT * FROM patients WHERE id = :id")
    suspend fun byId(id: Long): PatientEntity?

    @Query("SELECT COUNT(*) FROM patients")
    fun count(): Flow<Int>
}
