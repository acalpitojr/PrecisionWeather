package com.morningday.precisionweather.data.datasource.remote.model

val WEATHER_RESPONSE_SAMPLE = """
{
  "location": {
    "name": "San Tan Valley, AZ",
    "lat": 33.191,
    "lon": -111.528,
    "tz": "America/Phoenix"
  },
  "current": {
    "time": "2025-08-14T14:00:00-07:00",
    "temp_f": 72,
    "temp_c": 22.2,
    "feels_like_f": 70,
    "feels_like_c": 21.1,
    "condition": "Sunny",
    "icon": "sunny",
    "humidity": 35,
    "wind_mph": 7,
    "wind_kph": 11,
    "sunrise": "2025-08-14T05:36:00-07:00",
    "sunset": "2025-08-14T19:18:00-07:00"
  },
  "hourly": [
    {
      "time": "2025-08-14T13:00:00-07:00",
      "temp_f": 71,
      "temp_c": 21.7,
      "condition": "Sunny",
      "icon": "sunny"
    },
    {
      "time": "2025-08-14T14:00:00-07:00",
      "temp_f": 72,
      "temp_c": 22.2,
      "condition": "Partly cloudy",
      "icon": "partly_cloudy"
    }
  ],
  "daily": [
    {
      "date": "2025-08-14",
      "high_f": 95,
      "low_f": 68,
      "high_c": 35.0,
      "low_c": 20.0,
      "condition": "Sunny",
      "icon": "sunny"
    }
  ],
  "icon_key": {
    "sunny": "ic_sunny",
    "partly_cloudy": "ic_partly_cloudy",
    "cloudy": "ic_cloudy",
    "rain": "ic_rain",
    "thunder": "ic_thunder"
  },
  "units": {
    "temperature": "F",
    "wind": "mph"
  }
}
""".trimIndent()
