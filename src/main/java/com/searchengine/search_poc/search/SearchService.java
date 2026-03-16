package com.searchengine.search_poc.search;

import com.searchengine.search_poc.model.Property;

import java.util.List;

public interface SearchService {

    List<Property> search(
            String query) throws Exception;

    List<Property> searchByCity(
            String query,
            String city) throws Exception;

    List<Property> searchByPriceRange(
            String query,
            Double minPrice,
            Double maxPrice) throws Exception;

    List<Property> searchSortedByPrice(
            String query) throws Exception;
}
