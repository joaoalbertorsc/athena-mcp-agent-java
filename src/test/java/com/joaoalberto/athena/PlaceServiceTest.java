package com.joaoalberto.athena;

import static org.assertj.core.api.Assertions.assertThat;

import com.joaoalberto.athena.dto.ItemDetails.Fact;
import com.joaoalberto.athena.service.PlaceService;
import java.util.List;
import org.junit.jupiter.api.Test;

class PlaceServiceTest {

    private final PlaceService service = new PlaceService(new FakeClient());

    @Test
    void searchNormalizesPlacesAndReportsTheMissingOnes() {
        var result = service.search(List.of("Toronto", "Toronto", "Nowhere"));

        assertThat(result.notFound()).containsExactly("Nowhere");
        assertThat(result.items()).singleElement().satisfies(item -> {
            assertThat(item.subtitle()).isEqualTo("Ontario, Canada");
            assertThat(item.status()).isEqualTo("Rain");
        });
    }

    @Test
    void detailsSummarizeTheForecast() {
        var details = service.getDetails("1");

        assertThat(details.facts()).contains(
                new Fact("Week low", "-3.0 °C"), new Fact("Week high", "8.0 °C"), new Fact("Precipitation", "1.5 mm"));
        assertThat(details.series().points()).hasSize(2);
    }
}
