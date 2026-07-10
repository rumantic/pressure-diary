package ru.sitebill.pressurediary.data

import kotlinx.coroutines.flow.Flow

class MeasurementRepository(private val dao: MeasurementDao) {

    fun observeAll(): Flow<List<MeasurementEntry>> = dao.observeAll()

    fun observeLatest(): Flow<MeasurementEntry?> = dao.observeLatest()

    fun observeSince(fromMillis: Long): Flow<List<MeasurementEntry>> = dao.observeSince(fromMillis)

    fun observeById(id: Long): Flow<MeasurementEntry?> = dao.observeById(id)

    suspend fun getById(id: Long): MeasurementEntry? = dao.getById(id)

    /** Inserts a new entry, or updates it in place when [entry] already has an id. */
    suspend fun save(entry: MeasurementEntry): Long =
        if (entry.id == 0L) dao.insert(entry) else { dao.update(entry); entry.id }

    suspend fun delete(entry: MeasurementEntry) = dao.delete(entry)

    suspend fun deleteAll() = dao.deleteAll()
}
