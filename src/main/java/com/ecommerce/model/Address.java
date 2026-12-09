package com.ecommerce.model;

import java.util.UUID;

public record Address(UUID id, String country, String city, String street , String postalCode) {
    public Address {
        if (id == null || country == null || city == null || street == null || postalCode == null)
            this.returnNullException();

        if (country.isBlank() || city.isBlank() || street.isBlank() || postalCode.isBlank())
            throw new IllegalArgumentException("All address fields are required and must not be empty");
    }

    private void returnNullException() {
        throw new IllegalArgumentException("Null value is not a valid argument");
    }
}
