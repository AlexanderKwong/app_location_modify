package com.example.locationchanger.domain.model

data class AppSettings(
    val defaultDuration: Int = 30,
    val enableRandomOffset: Boolean = false,
    val randomOffsetRadius: Float = 100f,
    val defaultAccuracy: Float = 1f,
    val themeMode: String = "system",
    val lastSelectedProvince: String? = null,
    val lastSelectedCity: String? = null,
    val lastSelectedDistrict: String? = null,
    val mockLocationEnabled: Boolean = false
)
