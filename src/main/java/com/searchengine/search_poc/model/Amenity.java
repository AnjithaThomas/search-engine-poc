package com.searchengine.search_poc.model;

public enum Amenity {
    PARKING,
    BALCONY,
    GARDEN,
    ELEVATOR,
    POOL,
    GYM,
    STORAGE,
    TERRACE,
    FIREPLACE;

    public String getValue() {
        return name().toLowerCase();
    }
    }