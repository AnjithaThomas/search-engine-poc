package com.searchengine.search_poc.controller;


import com.searchengine.search_poc.model.Property;
import com.searchengine.search_poc.search.lucene.LuceneSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/lucene")
@RequiredArgsConstructor
public class LuceneSearchController {

    private final LuceneSearchService luceneSearchService;

    @GetMapping("/search")
    public ResponseEntity<List<Property>> search(
            @RequestParam String query) throws Exception {
        log.debug("Lucene search: {}", query);
        return ResponseEntity.ok(
                luceneSearchService.search(query));
    }

    @GetMapping("/search/city")
    public ResponseEntity<List<Property>> searchByCity(
            @RequestParam String query,
            @RequestParam String city) throws Exception {
        return ResponseEntity.ok(
                luceneSearchService
                        .searchByCity(query, city));
    }

    @GetMapping("/search/price")
    public ResponseEntity<List<Property>> searchByPrice(
            @RequestParam String query,
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice) throws Exception {
        return ResponseEntity.ok(
                luceneSearchService
                        .searchByPriceRange(
                                query, minPrice, maxPrice));
    }

    @GetMapping("/search/sorted")
    public ResponseEntity<List<Property>> searchSorted(
            @RequestParam String query) throws Exception {
        return ResponseEntity.ok(
                luceneSearchService
                        .searchSortedByPrice(query));
    }
}
