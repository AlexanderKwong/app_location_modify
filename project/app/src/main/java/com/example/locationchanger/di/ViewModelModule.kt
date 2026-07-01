package com.example.locationchanger.di

import com.example.locationchanger.data.repository.AdministrativeRegionRepositoryImpl
import com.example.locationchanger.data.repository.AppSettingsRepositoryImpl
import com.example.locationchanger.data.repository.FavoriteLocationRepositoryImpl
import com.example.locationchanger.data.repository.LocationHistoryRepositoryImpl
import com.example.locationchanger.domain.repository.AdministrativeRegionRepository
import com.example.locationchanger.domain.repository.AppSettingsRepository
import com.example.locationchanger.domain.repository.FavoriteLocationRepository
import com.example.locationchanger.domain.repository.LocationHistoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindLocationHistoryRepository(
        impl: LocationHistoryRepositoryImpl
    ): LocationHistoryRepository
    
    @Binds
    @Singleton
    abstract fun bindFavoriteLocationRepository(
        impl: FavoriteLocationRepositoryImpl
    ): FavoriteLocationRepository
    
    @Binds
    @Singleton
    abstract fun bindAppSettingsRepository(
        impl: AppSettingsRepositoryImpl
    ): AppSettingsRepository
    
    @Binds
    @Singleton
    abstract fun bindAdministrativeRegionRepository(
        impl: AdministrativeRegionRepositoryImpl
    ): AdministrativeRegionRepository
}
