package com.morningday.precisionweather.di

import com.morningday.precisionweather.data.repository.WeatherRepositoryImpl
import com.morningday.precisionweather.domain.WeatherRepositoryInterface
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn (SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideWeatherRepo(): WeatherRepositoryInterface{
        return WeatherRepositoryImpl()
    }
}