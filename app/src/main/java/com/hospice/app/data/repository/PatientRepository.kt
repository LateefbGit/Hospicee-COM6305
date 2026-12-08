package com.hospice.app.data.repository

import com.hospice.app.data.dao.PatientDao
import com.hospice.app.data.entities.PatientEntity
import kotlinx.coroutines.flow.Flow

class PatientRepository(private val dao: PatientDao) {
    fun patients(query: String = ""): Flow<List<PatientEntity>> =
        if (query.isBlank()) dao.all() else dao.search(query.trim())

    fun count(): Flow<Int> = dao.count()
    suspend fun get(id: Long) = dao.byId(id)
    suspend fun add(p: PatientEntity) = dao.insert(p)
    suspend fun update(p: PatientEntity) = dao.update(p)
}
