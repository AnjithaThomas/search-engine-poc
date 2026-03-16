package com.searchengine.search_poc.integration;



import com.searchengine.search_poc.model.Property;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest
                .WebEnvironment.RANDOM_PORT)
class SearchIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    // ==================
    // MariaDB Tests
    // ==================

    @Test
    @DisplayName("MariaDB: basic search " +
            "returns results")
    void mariaDbBasicSearchReturnsResults() {
        // When
        ResponseEntity<List<Property>> response =
                restTemplate.exchange(
                        baseUrl() +
                                "/api/mariadb/search" +
                                "?query=apartment",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference
                        <List<Property>>() {});

        // Then
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .isNotEmpty();
        assertThat(response.getBody().size())
                .isLessThanOrEqualTo(100);
    }

    @Test
    @DisplayName("MariaDB: city filter " +
            "returns correct results")
    void mariaDbCityFilterReturnsCorrectResults() {
        // When
        ResponseEntity<List<Property>> response =
                restTemplate.exchange(
                        baseUrl() +
                                "/api/mariadb/search/city" +
                                "?query=apartment&city=Berlin",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference
                        <List<Property>>() {});

        // Then
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .isNotEmpty();
        assertThat(response.getBody())
                .allMatch(p -> p.getCity()
                        .equals("Berlin"));
    }

    @Test
    @DisplayName("MariaDB: price range " +
            "returns correct results")
    void mariaDbPriceRangeReturnsCorrectResults() {
        // When
        ResponseEntity<List<Property>> response =
                restTemplate.exchange(
                        baseUrl() +
                                "/api/mariadb/search/price" +
                                "?query=house" +
                                "&minPrice=100000" +
                                "&maxPrice=500000",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference
                        <List<Property>>() {});

        // Then
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .isNotEmpty();
        assertThat(response.getBody())
                .allMatch(p ->
                        p.getPrice() >= 100000.0 &&
                                p.getPrice() <= 500000.0);
    }

    @Test
    @DisplayName("MariaDB: sorted search " +
            "returns price ordered results")
    void mariaDbSortedSearchReturnsPriceOrdered() {
        // When
        ResponseEntity<List<Property>> response =
                restTemplate.exchange(
                        baseUrl() +
                                "/api/mariadb/search/sorted" +
                                "?query=villa",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference
                        <List<Property>>() {});

        // Then
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .isNotEmpty();

        // Verify sorted order
        List<Property> results = response.getBody();
        for (int i = 0; i < results.size() - 1; i++) {
            assertThat(results.get(i).getPrice())
                    .isLessThanOrEqualTo(
                            results.get(i + 1)
                                    .getPrice());
        }
    }

    @Test
    @DisplayName("MariaDB: JSON amenity search " +
            "returns results")
    void mariaDbJsonAmenitySearchReturnsResults() {
        // When
        ResponseEntity<List<Property>> response =
                restTemplate.exchange(
                        baseUrl() +
                                "/api/mariadb/search/amenity" +
                                "?query=apartment" +
                                "&amenity=PARKING",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference
                        <List<Property>>() {});

        // Then
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .isNotEmpty();
    }

    // ==================
    // Lucene Tests
    // ==================

    @Test
    @DisplayName("Lucene: basic search " +
            "returns results")
    void luceneBasicSearchReturnsResults()
            throws Exception {
        // When
        ResponseEntity<List<Property>> response =
                restTemplate.exchange(
                        baseUrl() +
                                "/api/lucene/search" +
                                "?query=apartment",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference
                        <List<Property>>() {});

        // Then
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .isNotEmpty();
    }

    @Test
    @DisplayName("Lucene: city filter " +
            "returns results")
    void luceneCityFilterReturnsResults() {
        // When
        ResponseEntity<List<Property>> response =
                restTemplate.exchange(
                        baseUrl() +
                                "/api/lucene/search/city" +
                                "?query=apartment&city=Berlin",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference
                        <List<Property>>() {});

        // Then
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .isNotEmpty();
    }

    @Test
    @DisplayName("Lucene: price range " +
            "returns results")
    void lucenePriceRangeReturnsResults() {
        // When
        ResponseEntity<List<Property>> response =
                restTemplate.exchange(
                        baseUrl() +
                                "/api/lucene/search/price" +
                                "?query=house" +
                                "&minPrice=100000" +
                                "&maxPrice=500000",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference
                        <List<Property>>() {});

        // Then
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .isNotEmpty();
    }

    @Test
    @DisplayName("Lucene: sorted search " +
            "returns results")
    void luceneSortedSearchReturnsResults() {
        // When
        ResponseEntity<List<Property>> response =
                restTemplate.exchange(
                        baseUrl() +
                                "/api/lucene/search/sorted" +
                                "?query=villa",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference
                        <List<Property>>() {});

        // Then
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .isNotEmpty();
    }
}