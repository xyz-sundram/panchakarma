package com.dreamweavers.panchkarma.database

import androidx.room.*
import com.dreamweavers.panchkarma.model.Therapy
import com.dreamweavers.panchkarma.model.TherapyStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface TherapyDao {
    @Query("SELECT * FROM therapies ORDER BY scheduledTime DESC")
    fun getAllTherapies(): Flow<List<Therapy>>

    @Query("SELECT * FROM therapies WHERE status = :status LIMIT 1")
    suspend fun getTherapyByStatus(status: TherapyStatus): Therapy?

    @Query("SELECT * FROM therapies WHERE status = :status LIMIT 1")
    fun observeTherapyByStatus(status: TherapyStatus): Flow<Therapy?>

    @Insert
    suspend fun insertTherapy(therapy: Therapy)

    @Insert
    suspend fun insertTherapies(therapies: List<Therapy>)

    @Update
    suspend fun updateTherapy(therapy: Therapy)

    @Delete
    suspend fun deleteTherapy(therapy: Therapy)

    @Query("SELECT COUNT(*) FROM therapies")
    suspend fun getTherapyCount(): Int
}