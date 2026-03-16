package com.searchengine.search_poc.search.mariadb;

import com.searchengine.search_poc.model.Property;
import com.searchengine.search_poc.repository.PropertyRepository;
import com.searchengine.search_poc.search.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MariaDbSearchService implements SearchService {

    private final PropertyRepository propertyRepository;

    @Override
    public List<Property> search(String query) {
        log.debug("MariaDB search: {}", query);
        return propertyRepository.fullTextSearch(query);
    }

    @Override
    public List<Property> searchByCity(
            String query, String city) {
        log.debug("MariaDB city search: {}", city);
        return propertyRepository
                .fullTextSearchByCity(query, city);
    }

    @Override
    public List<Property> searchByPriceRange(
            String query,
            Double minPrice,
            Double maxPrice) {
        log.debug("MariaDB price search: {}-{}", minPrice, maxPrice);
        return propertyRepository
                .fullTextSearchByPriceRange(
                        query, minPrice, maxPrice);
    }

    @Override
    public List<Property> searchSortedByPrice(
            String query) {
        log.debug("MariaDB sorted search: {}", query);
        return propertyRepository
                .fullTextSearchSortedByPrice(query);
    }
    // fulltext + json fun
    public List<Property> searchWithAmenity(
            String query, String amenity) {
        return propertyRepository
                .fullTextSearchWithAmenity(query, amenity);
    }


}
