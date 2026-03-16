package com.searchengine.search_poc.benchmark;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/benchmark")
@RequiredArgsConstructor
public class BenchmarkController {

    private final BenchmarkService benchmarkService;

    @GetMapping("/run")
    public ResponseEntity<List<BenchmarkResult>> run()
            throws Exception {
        log.info("Starting benchmark...");
        return ResponseEntity.ok(
                benchmarkService.runBenchmark());
    }
}
