package com.example.locationchanger.domain.model

data class Province(
    val name: String,
    val cities: List<City>
)

data class City(
    val name: String,
    val districts: List<String>
)
