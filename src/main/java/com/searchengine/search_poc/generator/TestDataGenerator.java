package com.searchengine.search_poc.generator;

import com.github.javafaker.Faker;
import com.searchengine.search_poc.model.Property;
import com.searchengine.search_poc.repository.PropertyRepository;
import com.searchengine.search_poc.search.lucene.LuceneSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@Component
@RequiredArgsConstructor
public class TestDataGenerator
        implements CommandLineRunner {

    private final PropertyRepository propertyRepository;
    private final LuceneSearchService luceneSearchService;

    private final Faker faker = new Faker();
    private final Random random = new Random();

    private static final String[] CITIES = {
            "Berlin", "Munich", "Hamburg",
            "Frankfurt", "Cologne", "Stuttgart",
            "Dusseldorf", "Leipzig", "Dresden"
    };

    private static final String[] PROPERTY_TYPES = {
            "apartment", "house", "villa",
            "studio", "penthouse", "duplex"
    };

    private static final String[] AMENITIES = {
            "parking", "balcony", "garden",
            "elevator", "pool", "gym",
            "storage", "terrace", "fireplace"
    };

    private static final String[] CONDITIONS = {
            "new", "renovated", "good",
            "needs_renovation", "excellent"
    };

    private static final String[] HEATING = {
            "central", "gas", "electric",
            "floor", "solar"
    };

    private static final int BATCH_SIZE = 1000;
    private static final int TOTAL_RECORDS = 500000;

    @Override
    public void run(String... args) throws Exception {
        if (propertyRepository.count() > 0) {
            log.info("Data already exists, " +
                    "skipping generation");
            return;
        }

        log.info("Starting test data generation...");
        log.info("Generating {} properties",
                TOTAL_RECORDS);

        long startTime = System.currentTimeMillis();
        List<Property> batch = new ArrayList<>();

        for (int i = 0; i < TOTAL_RECORDS; i++) {
            batch.add(generateProperty());

            if (batch.size() == BATCH_SIZE) {
                propertyRepository.saveAll(batch);
                batch.clear();
                log.info("Inserted {} / {} records",
                        i + 1, TOTAL_RECORDS);
            }
        }

        if (!batch.isEmpty()) {
            propertyRepository.saveAll(batch);
        }

        long endTime = System.currentTimeMillis();
        log.info("Data generation completed in {} seconds",
                (endTime - startTime) / 1000);
        log.info("Total records: {}",
                propertyRepository.count());

        // Rebuild Lucene index AFTER data generation!
        log.info("Rebuilding Lucene index " +
                "after data generation...");
        luceneSearchService.rebuildIndex();
        log.info("Lucene index ready!");
    }

    private Property generateProperty() {
        String city = CITIES[
                random.nextInt(CITIES.length)];
        String type = PROPERTY_TYPES[
                random.nextInt(PROPERTY_TYPES.length)];

        return Property.builder()
                .title(generateTitle(type, city))
                .description(
                        faker.lorem().paragraph(3))
                .city(city)
                .zipCode(faker.address().zipCode())
                .propertyType(type)
                .price(generatePrice(type))
                .areaSqm(generateArea(type))
                .rooms(generateRooms(type))
                .yearBuilt(2000 + random.nextInt(24))
                .features(generateFeatures())
                .build();
    }

    private String generateFeatures() {
        // Pick random amenities
        List<String> selectedAmenities =
                new ArrayList<>();
        for (String amenity : AMENITIES) {
            if (random.nextBoolean()) {
                selectedAmenities.add(
                        "\"" + amenity + "\"");
            }
        }

        // Make sure at least one amenity exists
        if (selectedAmenities.isEmpty()) {
            selectedAmenities.add("\"parking\"");
        }

        String condition = CONDITIONS[
                random.nextInt(CONDITIONS.length)];
        String heating = HEATING[
                random.nextInt(HEATING.length)];

        return String.format(
                "{\"amenities\": [%s], " +
                        "\"condition\": \"%s\", " +
                        "\"heating\": \"%s\"}",
                String.join(",", selectedAmenities),
                condition,
                heating);
    }

    private String generateTitle(
            String type, String city) {
        return String.format(
                "%s %s in %s with %d rooms",
                faker.commerce().productName(),
                type,
                city,
                generateRooms(type));
    }

    private Double generatePrice(String type) {
        return switch (type) {
            case "villa" ->
                    500000 + random.nextDouble() * 2000000;
            case "penthouse" ->
                    400000 + random.nextDouble() * 1500000;
            case "house" ->
                    200000 + random.nextDouble() * 800000;
            case "duplex" ->
                    150000 + random.nextDouble() * 500000;
            case "apartment" ->
                    100000 + random.nextDouble() * 400000;
            default ->
                    50000 + random.nextDouble() * 200000;
        };
    }

    private Double generateArea(String type) {
        return switch (type) {
            case "villa" ->
                    200 + random.nextDouble() * 500;
            case "penthouse" ->
                    150 + random.nextDouble() * 300;
            case "house" ->
                    100 + random.nextDouble() * 200;
            case "duplex" ->
                    80 + random.nextDouble() * 150;
            case "apartment" ->
                    40 + random.nextDouble() * 100;
            default ->
                    25 + random.nextDouble() * 50;
        };
    }

    private Integer generateRooms(String type) {
        return switch (type) {
            case "villa" -> 5 + random.nextInt(5);
            case "penthouse" -> 4 + random.nextInt(3);
            case "house" -> 3 + random.nextInt(4);
            case "duplex" -> 3 + random.nextInt(3);
            case "apartment" -> 1 + random.nextInt(4);
            default -> 1;
        };
    }
}