package com.searchengine.search_poc.benchmark;


import com.searchengine.search_poc.model.Property;
import com.searchengine.search_poc.search.lucene.LuceneSearchService;
import com.searchengine.search_poc.search.mariadb.MariaDbSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BenchmarkService {

    private final MariaDbSearchService mariaDbSearchService;
    private final LuceneSearchService luceneSearchService;

    // Number of times to run each query
    private static final int ITERATIONS = 10;

    public List<BenchmarkResult> runBenchmark() throws Exception {

        List<BenchmarkResult> results = new ArrayList<>();

        // Scenario 1 - Basic full text search
        results.add(benchmarkSearch(
                "Full Text Search",
                "apartment"));

        // Scenario 2 - City filter
        results.add(benchmarkCitySearch(
                "City Filter Search",
                "apartment",
                "Berlin"));

        // Scenario 3 - Price range
        results.add(benchmarkPriceSearch(
                "Price Range Search",
                "house",
                100000.0,
                500000.0));

        // Scenario 4 - Sorted by price
        results.add(benchmarkSortedSearch(
                "Sorted By Price",
                "villa"));

        // Print results to console
        printResults(results);

        return results;
    }

    private BenchmarkResult benchmarkSearch(
            String scenario,
            String query) throws Exception {

        // Warmup run (not measured)
        mariaDbSearchService.search(query);
        luceneSearchService.search(query);

        // MariaDB - run multiple times
        long mariaDbTotal = 0;
        int mariaDbCount = 0;
        for (int i = 0; i < ITERATIONS; i++) {
            long start = System.currentTimeMillis();
            List<Property> results =
                    mariaDbSearchService.search(query);
            mariaDbTotal +=
                    System.currentTimeMillis() - start;
            mariaDbCount = results.size();
        }

        // Lucene - run multiple times
        long luceneTotal = 0;
        int luceneCount = 0;
        for (int i = 0; i < ITERATIONS; i++) {
            long start = System.currentTimeMillis();
            List<Property> results =
                    luceneSearchService.search(query);
            luceneTotal +=
                    System.currentTimeMillis() - start;
            luceneCount = results.size();
        }

        return buildResult(
                scenario,
                query,
                mariaDbTotal / ITERATIONS,
                luceneTotal / ITERATIONS,
                mariaDbCount,
                luceneCount);
    }

    private BenchmarkResult benchmarkCitySearch(
            String scenario,
            String query,
            String city) throws Exception {

        // Warmup
        mariaDbSearchService.searchByCity(query, city);
        luceneSearchService.searchByCity(query, city);

        long mariaDbTotal = 0;
        int mariaDbCount = 0;
        for (int i = 0; i < ITERATIONS; i++) {
            long start = System.currentTimeMillis();
            List<Property> results =
                    mariaDbSearchService
                            .searchByCity(query, city);
            mariaDbTotal +=
                    System.currentTimeMillis() - start;
            mariaDbCount = results.size();
        }

        long luceneTotal = 0;
        int luceneCount = 0;
        for (int i = 0; i < ITERATIONS; i++) {
            long start = System.currentTimeMillis();
            List<Property> results =
                    luceneSearchService
                            .searchByCity(query, city);
            luceneTotal +=
                    System.currentTimeMillis() - start;
            luceneCount = results.size();
        }

        return buildResult(
                scenario,
                query + " city=" + city,
                mariaDbTotal / ITERATIONS,
                luceneTotal / ITERATIONS,
                mariaDbCount,
                luceneCount);
    }

    private BenchmarkResult benchmarkPriceSearch(
            String scenario,
            String query,
            Double minPrice,
            Double maxPrice) throws Exception {

        // Warmup
        mariaDbSearchService.searchByPriceRange(
                query, minPrice, maxPrice);
        luceneSearchService.searchByPriceRange(
                query, minPrice, maxPrice);

        long mariaDbTotal = 0;
        int mariaDbCount = 0;
        for (int i = 0; i < ITERATIONS; i++) {
            long start = System.currentTimeMillis();
            List<Property> results =
                    mariaDbSearchService
                            .searchByPriceRange(
                                    query,
                                    minPrice,
                                    maxPrice);
            mariaDbTotal +=
                    System.currentTimeMillis() - start;
            mariaDbCount = results.size();
        }

        long luceneTotal = 0;
        int luceneCount = 0;
        for (int i = 0; i < ITERATIONS; i++) {
            long start = System.currentTimeMillis();
            List<Property> results =
                    luceneSearchService
                            .searchByPriceRange(
                                    query,
                                    minPrice,
                                    maxPrice);
            luceneTotal +=
                    System.currentTimeMillis() - start;
            luceneCount = results.size();
        }

        return buildResult(
                scenario,
                query + " price=" +
                        minPrice + "-" + maxPrice,
                mariaDbTotal / ITERATIONS,
                luceneTotal / ITERATIONS,
                mariaDbCount,
                luceneCount);
    }

    private BenchmarkResult benchmarkSortedSearch(
            String scenario,
            String query) throws Exception {

        // Warmup
        mariaDbSearchService.searchSortedByPrice(query);
        luceneSearchService.searchSortedByPrice(query);

        long mariaDbTotal = 0;
        int mariaDbCount = 0;
        for (int i = 0; i < ITERATIONS; i++) {
            long start = System.currentTimeMillis();
            List<Property> results =
                    mariaDbSearchService
                            .searchSortedByPrice(query);
            mariaDbTotal +=
                    System.currentTimeMillis() - start;
            mariaDbCount = results.size();
        }

        long luceneTotal = 0;
        int luceneCount = 0;
        for (int i = 0; i < ITERATIONS; i++) {
            long start = System.currentTimeMillis();
            List<Property> results =
                    luceneSearchService
                            .searchSortedByPrice(query);
            luceneTotal +=
                    System.currentTimeMillis() - start;
            luceneCount = results.size();
        }

        return buildResult(
                scenario,
                query,
                mariaDbTotal / ITERATIONS,
                luceneTotal / ITERATIONS,
                mariaDbCount,
                luceneCount);
    }

    private BenchmarkResult buildResult(
            String scenario,
            String query,
            long mariaDbMs,
            long luceneMs,
            int mariaDbCount,
            int luceneCount) {

        // Calculate winner
        String winner = mariaDbMs < luceneMs
                ? "MariaDB" : "Lucene";

        // Calculate speed difference
        double diff = mariaDbMs > 0 && luceneMs > 0
                ? Math.abs(mariaDbMs - luceneMs) * 100.0
                / Math.max(mariaDbMs, luceneMs)
                : 0;

        log.info("""
                Scenario: {}
                MariaDB: {}ms ({} results)
                Lucene:  {}ms ({} results)
                Winner:  {} ({}% faster)
                """,
                scenario,
                mariaDbMs, mariaDbCount,
                luceneMs, luceneCount,
                winner, String.format("%.1f", diff));

        return BenchmarkResult.builder()
                .scenario(scenario)
                .query(query)
                .mariaDbTimeMs(mariaDbMs)
                .luceneTimeMs(luceneMs)
                .mariaDbResultCount(mariaDbCount)
                .luceneResultCount(luceneCount)
                .winner(winner)
                .speedDifferencePercent(diff)
                .build();
    }

    private void printResults(
            List<BenchmarkResult> results) {
        log.info("\n");
        log.info("=============================");
        log.info("   BENCHMARK RESULTS");
        log.info("=============================");
        log.info("{} | {} | {} | {}",
                padRight("Scenario", 25),
                padRight("MariaDB", 10),
                padRight("Lucene", 10),
                "Winner");
        log.info("-".repeat(60));

        for (BenchmarkResult r : results) {
            log.info("{} | {}ms | {}ms | {} ({}% faster)",
                    padRight(r.getScenario(), 25),
                    padRight(
                            String.valueOf(r.getMariaDbTimeMs()),
                            8),
                    padRight(
                            String.valueOf(r.getLuceneTimeMs()),
                            8),
                    r.getWinner(),
                    String.format("%.1f",
                            r.getSpeedDifferencePercent()));
        }
        log.info("=============================\n");
    }

    private String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }
}