package com.joaoalberto.athena.client;

import java.util.List;
import java.util.Optional;

/** Port to the public data source. Swap the implementation to change provider. */
public interface DataSourceClient {

    Optional<Place> findPlace(String name);

    Place getPlace(String id);

    List<CurrentWeather> getCurrent(List<Place> places);

    DailyForecast getForecast(Place place);
}
