package com.ecommerce.model;

import java.util.UUID;

public record Address(UUID id, String country, String city, String street , int postalCode) {
    @Override
    public String country() {
        return country;
    }

    @Override
    public String city() {
        return city;
    }

    @Override
    public String street() {
        return street;
    }

    @Override
    public int postalCode() {
        return postalCode;
    }
}
