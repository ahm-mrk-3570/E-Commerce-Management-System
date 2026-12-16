package com.ecommerce.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public record Address(UUID id, String country, String city, String street , String postalCode) implements Serializable {
    @Serial
    private static final long serialVersionUID = 2L;

    public Address {
        Objects.requireNonNull(id, "Id must not be null");
        Objects.requireNonNull(country, "Country must not be null");
        Objects.requireNonNull(city, "City must not be null");
        Objects.requireNonNull(street, "Street must not be null");
        Objects.requireNonNull(postalCode, "PostalCode must not be null");

        if (country.isBlank() || city.isBlank() || street.isBlank() || postalCode.isBlank())
            throw new IllegalArgumentException("All address fields are required and must not be empty");
    }
}
