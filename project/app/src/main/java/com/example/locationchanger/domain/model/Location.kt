package com.example.locationchanger.domain.model

data class Location(
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val name: String? = null
)
