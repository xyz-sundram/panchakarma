package com.dreamweavers.panchkarma.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "therapies")
data class Therapy(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val status: TherapyStatus,
    val scheduledTime: Date,
    val duration: Int = 60, // in minutes
    val therapist: String = "",
    val notes: String = ""
)

enum class TherapyStatus {
    COMPLETED,
    ONGOING,
    UPCOMING
}
