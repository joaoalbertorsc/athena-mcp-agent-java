package com.joaoalberto.athena;

import com.joaoalberto.athena.client.CurrentWeather;
import com.joaoalberto.athena.client.DailyForecast;
import com.joaoalberto.athena.client.DataSourceClient;
import com.joaoalberto.athena.client.Place;
import java.util.List;
import java.util.Optional;

class FakeClient implements DataSourceClient {

    private static final Place TORONTO =
            new Place(1, "Toronto", 43.7, -79.4, "Canada", "Ontario", "America/Toronto", 2_700_000L);

    @Override
    public Optional<Place> findPlace(String name) {
        return Optional.of(TORONTO).filter(place -> place.name().equals(name));
    }

    @Override
    public Place getPlace(String id) {
        return Optional.of(TORONTO).filter(place -> id.equals("1")).orElseThrow();
    }

    @Override
    public List<CurrentWeather> getCurrent(List<Place> places) {
        return places.stream().map(place -> new CurrentWeather(20, 80, 5, 61)).toList();
    }

    @Override
    public DailyForecast getForecast(Place place) {
        return new DailyForecast(List.of("2026-01-01", "2026-01-02"), List.of(5.0, 8.0), List.of(-3.0, 1.0),
                List.of(1.2, 0.3));
    }
}
