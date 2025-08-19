package com.morningday.precisionweather.di

import com.morningday.precisionweather.data.datasource.remote.model.RemoteDataSourceImpl
import com.morningday.precisionweather.data.datasource.remote.model.RemoteDataSourceInterface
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
    fun provideWeatherRepo(remoteDataSource: RemoteDataSourceInterface): WeatherRepositoryInterface{
        return WeatherRepositoryImpl(remoteDataSource)
    }

    @Provides
    @Singleton
    fun provideRemoteDataSource(): RemoteDataSourceInterface{
        return RemoteDataSourceImpl()
    }
}