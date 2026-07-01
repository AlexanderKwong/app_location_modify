package com.example.locationchanger.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val locationId: Long,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val name: String? = null,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
