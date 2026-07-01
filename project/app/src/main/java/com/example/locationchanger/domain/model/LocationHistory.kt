package com.example.locationchanger.domain.model

import java.time.LocalDateTime

data class LocationHistory(
    val id: Long = 0,
    val locationId: Long,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val name: String? = null,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
