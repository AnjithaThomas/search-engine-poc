package com.searchengine.search_poc.repository;

import com.searchengine.search_poc.model.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    // Full text search
    @Query(value = """
            SELECT * FROM properties
            WHERE MATCH(title, description, city)
            AGAINST(:query IN NATURAL LANGUAGE MODE)
            LIMIT 100
            """, nativeQuery = true)
    List<Property> fullTextSearch(@Param("query") String query);

    // Full text search with city filter
    @Query(value = """
            SELECT * FROM properties
            WHERE MATCH(title, description, city)
            AGAINST(:query IN NATURAL LANGUAGE MODE)
            AND city = :city
            LIMIT 100
            """, nativeQuery = true)
    List<Property> fullTextSearchByCity(
            @Param("query") String query,
            @Param("city") String city);

    // Full text search with price range
    @Query(value = """
            SELECT * FROM properties
            WHERE MATCH(title, description, city)
            AGAINST(:query IN NATURAL LANGUAGE MODE)
            AND price BETWEEN :minPrice AND :maxPrice
            LIMIT 100
            """, nativeQuery = true)
    List<Property> fullTextSearchByPriceRange(
            @Param("query") String query,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice);

    // Search with sorting by price
    @Query(value = """
            SELECT * FROM properties
            WHERE MATCH(title, description, city)
            AGAINST(:query IN NATURAL LANGUAGE MODE)
            ORDER BY price ASC
            LIMIT 100
            """, nativeQuery = true)
    List<Property> fullTextSearchSortedByPrice(
            @Param("query") String query);

    // Full text + JSON combined search
    @Query(value = """
        SELECT * FROM properties
        WHERE MATCH(title, description, city)
        AGAINST(:query IN NATURAL LANGUAGE MODE)
        AND JSON_CONTAINS(
            features,
            JSON_ARRAY(:amenity),
            '$.amenities')
        LIMIT 100
        """, nativeQuery = true)
    List<Property> fullTextSearchWithAmenity(
            @Param("query") String query,
            @Param("amenity") String amenity);

    // Search with Ids
    @Query("SELECT p FROM Property p WHERE p.id IN :ids")
    List<Property> findByIds(@Param("ids") List<Long> ids);
}