package com.morningday.precisionweather.data.datasource.remote.model

import com.google.gson.JsonObject
import org.json.JSONObject

interface RemoteDataSourceInterface {
    suspend fun fetchCurrentWeather():Result<JSONObject>
}