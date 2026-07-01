package com.example.locationchanger.domain.model

data class FavoriteLocation(
    val id: Long = 0,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val name: String,
    val note: String? = null
)
