package com.dreamweavers.panchkarma

import com.dreamweavers.panchkarma.database.TherapyDao
import com.dreamweavers.panchkarma.model.Therapy
import com.dreamweavers.panchkarma.model.TherapyStatus
import kotlinx.coroutines.flow.Flow

class TherapyRepository(
    private val therapyDao: TherapyDao
) {
    fun getAllTherapies(): Flow<List<Therapy>> = therapyDao.getAllTherapies()

    fun observeCurrentTherapy(): Flow<Therapy?> =
        therapyDao.observeTherapyByStatus(TherapyStatus.ONGOING)

    suspend fun ensureSeedData(seed: List<Therapy>) {
        val count = therapyDao.getTherapyCount()
        if (count == 0) {
            therapyDao.insertTherapies(seed)
        }
    }
}


