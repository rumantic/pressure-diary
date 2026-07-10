package ru.sitebill.pressurediary.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MeasurementDao {

    @Insert
    suspend fun insert(entry: MeasurementEntry): Long

    @Update
    suspend fun update(entry: MeasurementEntry)

    @Delete
    suspend fun delete(entry: MeasurementEntry)

    @Query("SELECT * FROM measurement_entries WHERE id = :id")
    suspend fun getById(id: Long): MeasurementEntry?

    @Query("SELECT * FROM measurement_entries WHERE id = :id")
    fun observeById(id: Long): Flow<MeasurementEntry?>

    @Query("SELECT * FROM measurement_entries ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<MeasurementEntry>>

    @Query("SELECT * FROM measurement_entries ORDER BY timestampMillis DESC LIMIT 1")
    fun observeLatest(): Flow<MeasurementEntry?>

    @Query("SELECT * FROM measurement_entries WHERE timestampMillis >= :fromMillis ORDER BY timestampMillis DESC")
    fun observeSince(fromMillis: Long): Flow<List<MeasurementEntry>>

    @Query("DELETE FROM measurement_entries")
    suspend fun deleteAll()
}
