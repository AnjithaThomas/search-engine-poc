package com.searchengine.search_poc.integration;


import com.searchengine.search_poc.benchmark.BenchmarkResult;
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
class BenchmarkIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    @Test
    @DisplayName("Benchmark runs successfully " +
            "and returns results")
    void benchmarkRunsSuccessfully() {
        // When
        ResponseEntity<List<BenchmarkResult>> response =
                restTemplate.exchange(
                        baseUrl() +
                                "/api/benchmark/run",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference
                        <List<BenchmarkResult>>() {});

        // Then
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .hasSize(4); // 4 scenarios
    }

    @Test
    @DisplayName("Benchmark has valid " +
            "results for all scenarios")
    void benchmarkHasValidResults() {
        // When
        ResponseEntity<List<BenchmarkResult>> response =
                restTemplate.exchange(
                        baseUrl() +
                                "/api/benchmark/run",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference
                        <List<BenchmarkResult>>() {});

        // Then
        List<BenchmarkResult> results =
                response.getBody();

        assertThat(results).isNotNull();

        results.forEach(result -> {
            // Each scenario has valid data
            assertThat(result.getScenario())
                    .isNotEmpty();
            assertThat(result.getMariaDbTimeMs())
                    .isGreaterThanOrEqualTo(0);
            assertThat(result.getLuceneTimeMs())
                    .isGreaterThanOrEqualTo(0);
            assertThat(result.getWinner())
                    .isIn("MariaDB", "Lucene");
            assertThat(result.getMariaDbResultCount())
                    .isEqualTo(100);
            assertThat(result.getLuceneResultCount())
                    .isEqualTo(100);
        });
    }

    @Test
    @DisplayName("Lucene is faster than " +
            "MariaDB for sorting")
    void luceneIsFasterForSorting() {
        // When
        ResponseEntity<List<BenchmarkResult>> response =
                restTemplate.exchange(
                        baseUrl() +
                                "/api/benchmark/run",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference
                        <List<BenchmarkResult>>() {});

        // Then
        List<BenchmarkResult> results =
                response.getBody();

        // Find sorted scenario
        BenchmarkResult sortedResult = results
                .stream()
                .filter(r -> r.getScenario()
                        .equals("Sorted By Price"))
                .findFirst()
                .orElseThrow();

        // Lucene should be faster for sorting
        assertThat(sortedResult.getLuceneTimeMs())
                .isLessThan(
                        sortedResult.getMariaDbTimeMs());
    }
}