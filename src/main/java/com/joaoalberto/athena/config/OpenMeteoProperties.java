package com.joaoalberto.athena.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.open-meteo")
public record OpenMeteoProperties(String geocodingUrl, String forecastUrl, Duration timeout) {
}
