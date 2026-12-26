package com.joaoalberto.athena.service;

import com.joaoalberto.athena.client.CurrentWeather;
import com.joaoalberto.athena.client.DataSourceClient;
import com.joaoalberto.athena.client.Place;
import com.joaoalberto.athena.dto.Item;
import com.joaoalberto.athena.dto.ItemDetails;
import com.joaoalberto.athena.dto.ItemDetails.Fact;
import com.joaoalberto.athena.dto.ItemDetails.Point;
import com.joaoalberto.athena.dto.ItemDetails.Series;
import com.joaoalberto.athena.dto.Metric;
import com.joaoalberto.athena.dto.SearchResult;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;

@Service
public class PlaceService {

    /** Upper bound of each WMO weather code range. */
    private static final NavigableMap<Integer, String> CONDITIONS = new TreeMap<>(Map.of(
            0, "Clear", 3, "Cloudy", 48, "Fog", 57, "Drizzle", 67, "Rain", 77, "Snow", 82, "Rain", 86, "Snow",
            99, "Thunderstorm"));

    private final DataSourceClient client;

    public PlaceService(DataSourceClient client) {
        this.client = client;
    }

    public SearchResult search(List<String> names) {
        var found = new LinkedHashSet<Place>();
        var notFound = new ArrayList<String>();
        names.forEach(name -> client.findPlace(name).ifPresentOrElse(found::add, () -> notFound.add(name)));

        var places = List.copyOf(found);
        var current = places.isEmpty() ? List.<CurrentWeather>of() : client.getCurrent(places);
        var items = IntStream.range(0, places.size()).mapToObj(i -> toItem(places.get(i), current.get(i))).toList();
        return new SearchResult("Current weather", "Open-Meteo", Instant.now().toString(), items, notFound);
    }

    public ItemDetails getDetails(String id) {
        var place = client.getPlace(id);
        var daily = client.getForecast(place);
        var rain = daily.precipitation().stream().mapToDouble(Double::doubleValue).sum();
        var population = place.population() == null ? "n/a" : String.format(Locale.US, "%,d", place.population());

        var facts = List.of(
                new Fact("Week low", Collections.min(daily.lows()) + " °C"),
                new Fact("Week high", Collections.max(daily.highs()) + " °C"),
                new Fact("Precipitation", String.format(Locale.US, "%.1f mm", rain)),
                new Fact("Population", population),
                new Fact("Time zone", Objects.requireNonNullElse(place.timezone(), "n/a")));
        var points = IntStream.range(0, daily.time().size())
                .mapToObj(i -> new Point(daily.time().get(i), daily.highs().get(i)))
                .toList();
        return new ItemDetails(id, place.name(), facts, new Series("Daily high, next 7 days", "°C", points));
    }

    private static Item toItem(Place place, CurrentWeather current) {
        var subtitle = Stream.of(place.admin1(), place.country()).filter(Objects::nonNull).collect(Collectors.joining(", "));
        var condition = CONDITIONS.ceilingEntry(current.weatherCode());
        var metrics = List.of(
                new Metric("temperature", "Temperature", current.temperature(), "°C"),
                new Metric("wind", "Wind", current.windSpeed(), "km/h"),
                new Metric("humidity", "Humidity", current.humidity(), "%"));
        return new Item(String.valueOf(place.id()), place.name(), subtitle,
                condition == null ? "Unknown" : condition.getValue(), metrics, place.latitude(), place.longitude());
    }
}
