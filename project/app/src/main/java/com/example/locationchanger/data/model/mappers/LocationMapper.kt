package com.example.locationchanger.data.model.mappers

import com.example.locationchanger.data.local.database.entity.HistoryEntity
import com.example.locationchanger.domain.model.LocationHistory
import java.time.LocalDateTime

object LocationMapper {
    
    fun fromEntity(entity: HistoryEntity): LocationHistory {
        return LocationHistory(
            id = entity.id,
            locationId = entity.locationId,
            latitude = entity.latitude,
            longitude = entity.longitude,
            address = entity.address,
            name = entity.name,
            timestamp = entity.timestamp
        )
    }
    
    fun toEntity(history: LocationHistory): HistoryEntity {
        return HistoryEntity(
            id = history.id,
            locationId = history.locationId,
            latitude = history.latitude,
            longitude = history.longitude,
            address = history.address,
            name = history.name,
            timestamp = history.timestamp
        )
    }
}
