package com.joaoalberto.athena.client;

import com.joaoalberto.athena.config.OpenMeteoProperties;
import java.util.List;
import java.util.Optional;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class OpenMeteoClient implements DataSourceClient {

    private static final String CURRENT = "?latitude={latitude}&longitude={longitude}"
            + "&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code";
    private static final String DAILY = "?latitude={latitude}&longitude={longitude}"
            + "&daily=temperature_2m_max,temperature_2m_min,precipitation_sum&timezone=auto&forecast_days=7";

    private final RestClient restClient;
    private final OpenMeteoProperties properties;

    OpenMeteoClient(RestClient restClient, OpenMeteoProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    public Optional<Place> findPlace(String name) {
        var response = restClient.get()
                .uri(properties.geocodingUrl() + "/search?name={name}&count=1", name)
                .retrieve().body(SearchResponse.class);
        return Optional.ofNullable(response.results()).flatMap(results -> results.stream().findFirst());
    }

    @Override
    public Place getPlace(String id) {
        return restClient.get().uri(properties.geocodingUrl() + "/get?id={id}", id).retrieve().body(Place.class);
    }

    @Override
    public List<CurrentWeather> getCurrent(List<Place> places) {
        var url = properties.forecastUrl() + CURRENT;
        var request = restClient.get().uri(url, join(places, Place::latitude), join(places, Place::longitude)).retrieve();
        // Open-Meteo returns a bare object, not an array, for a single location.
        var responses = places.size() == 1
                ? List.of(request.body(CurrentResponse.class))
                : request.body(new ParameterizedTypeReference<List<CurrentResponse>>() { });
        return responses.stream().map(CurrentResponse::current).toList();
    }

    @Override
    public DailyForecast getForecast(Place place) {
        return restClient.get()
                .uri(properties.forecastUrl() + DAILY, place.latitude(), place.longitude())
                .retrieve().body(DailyResponse.class).daily();
    }

    private static String join(List<Place> places, ToDoubleFunction<Place> coordinate) {
        return places.stream().map(place -> String.valueOf(coordinate.applyAsDouble(place))).collect(Collectors.joining(","));
    }

    private record SearchResponse(List<Place> results) {
    }

    private record CurrentResponse(CurrentWeather current) {
    }

    private record DailyResponse(DailyForecast daily) {
    }
}
