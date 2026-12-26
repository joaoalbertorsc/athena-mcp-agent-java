package com.joaoalberto.athena.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record DailyForecast(
        List<String> time,
        @JsonProperty("temperature_2m_max") List<Double> highs,
        @JsonProperty("temperature_2m_min") List<Double> lows,
        @JsonProperty("precipitation_sum") List<Double> precipitation) {
}
