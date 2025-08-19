package com.morningday.precisionweather.data.datasource.remote.model

import com.google.gson.JsonObject
import kotlinx.coroutines.delay
import org.json.JSONObject

class RemoteDataSourceImpl: RemoteDataSourceInterface {
    override suspend fun fetchCurrentWeather(): Result<JSONObject> {
        delay(5000)
        val jsonObj = JSONObject(WEATHER_RESPONSE_SAMPLE)
        return Result.success(jsonObj)
    }
}