package com.example.locationchanger.data.model.mappers

import com.example.locationchanger.data.local.database.entity.FavoriteEntity
import com.example.locationchanger.domain.model.FavoriteLocation

object FavoriteMapper {
    
    fun fromEntity(entity: FavoriteEntity): FavoriteLocation {
        return FavoriteLocation(
            id = entity.id,
            latitude = entity.latitude,
            longitude = entity.longitude,
            address = entity.address,
            name = entity.name,
            note = entity.note
        )
    }
    
    fun toEntity(favorite: FavoriteLocation): FavoriteEntity {
        return FavoriteEntity(
            id = favorite.id,
            latitude = favorite.latitude,
            longitude = favorite.longitude,
            address = favorite.address,
            name = favorite.name,
            note = favorite.note
        )
    }
}
