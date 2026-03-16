package com.searchengine.search_poc.controller;

import com.searchengine.search_poc.model.Amenity;
import com.searchengine.search_poc.model.Property;
import com.searchengine.search_poc.search.mariadb
        .MariaDbSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/mariadb")
@RequiredArgsConstructor
public class PropertyController {

    private final MariaDbSearchService mariaDbSearchService;

    @GetMapping("/search")
    public ResponseEntity<List<Property>> search(
            @RequestParam String query) {
        log.debug("MariaDB search: {}", query);
        return ResponseEntity.ok(
                mariaDbSearchService.search(query));
    }

    @GetMapping("/search/city")
    public ResponseEntity<List<Property>> searchByCity(
            @RequestParam String query,
            @RequestParam String city) {
        return ResponseEntity.ok(
                mariaDbSearchService
                        .searchByCity(query, city));
    }

    @GetMapping("/search/price")
    public ResponseEntity<List<Property>> searchByPrice(
            @RequestParam String query,
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice) {
        return ResponseEntity.ok(
                mariaDbSearchService
                        .searchByPriceRange(
                                query, minPrice, maxPrice));
    }

    @GetMapping("/search/sorted")
    public ResponseEntity<List<Property>> searchSorted(
            @RequestParam String query) {
        return ResponseEntity.ok(
                mariaDbSearchService
                        .searchSortedByPrice(query));
    }

    // Full text + JSON combined
    @GetMapping("/search/amenity")
    public ResponseEntity<List<Property>> searchWithAmenity(
            @RequestParam String query,
            @RequestParam Amenity amenity) {
        return ResponseEntity.ok(
                mariaDbSearchService
                        .searchWithAmenity(
                                query,
                                amenity.getValue()));
    }
}