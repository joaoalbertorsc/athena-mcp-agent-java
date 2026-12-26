package com.joaoalberto.athena.client;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CurrentWeather(
        @JsonProperty("temperature_2m") double temperature,
        @JsonProperty("relative_humidity_2m") double humidity,
        @JsonProperty("wind_speed_10m") double windSpeed,
        @JsonProperty("weather_code") int weatherCode) {
}
