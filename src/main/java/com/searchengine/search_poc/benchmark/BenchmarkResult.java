package com.searchengine.search_poc.benchmark;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BenchmarkResult {

    private String scenario;
    private String query;
    private long mariaDbTimeMs;
    private long luceneTimeMs;
    private int mariaDbResultCount;
    private int luceneResultCount;
    private String winner;
    private double speedDifferencePercent;
}