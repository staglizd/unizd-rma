package org.unizd.rma.putopis.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import org.unizd.rma.putopis.data.repository.CityRepositoryImpl
import org.unizd.rma.putopis.data.repository.PlaceRepositoryImpl
import org.unizd.rma.putopis.domain.repository.CityRepository
import org.unizd.rma.putopis.domain.repository.PlaceRepository

/** "Kad netko traži sučelje, daj mu implementaciju." */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCityRepository(impl: CityRepositoryImpl): CityRepository

    @Binds
    @Singleton
    abstract fun bindPlaceRepository(impl: PlaceRepositoryImpl): PlaceRepository
}
