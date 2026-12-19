package com.ecommerce.model;

import com.ecommerce.util.Identifiable;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public final class Category implements Serializable, Identifiable {
    @Serial
    private static final long serialVersionUID = 6L;

    /* FIELDS */
    private final UUID id;
    private String name;
    private String description;
    /* FIELDS */

    /* CONSTRUCTOR */
    public Category(String name, String description) {
        Objects.requireNonNull(name, "Name must not be null");
        Objects.requireNonNull(description, "Description must not be null");

        this.id = UUID.randomUUID();
        if (name.isBlank() || description.isBlank())
            throw new IllegalArgumentException("Plaese fill out the form.");

        this.name = name;
        this.description = description;
    }
    /* CONSTRUCTOR */

    /* GETTERS */
    public UUID getId() {
        return id;
    }

    public synchronized String getName() {
        return name;
    }

    public synchronized String getDescription() {
        return description;
    }
    /* GETTERS */

    /* METHODS */
    private void validateNotBlank(String str) {
        Objects.requireNonNull(str, "Entry must not be null");

        if (str.isBlank()) {
            throw new IllegalArgumentException("please fill out the form");
        }
    }

    public synchronized void updateName(String name) {
        Objects.requireNonNull(name, "Name must not be null");
        validateNotBlank(name);
        this.name = name;
    }

    public synchronized void updateDescription(String description) {
        Objects.requireNonNull(description, "Description must not be null");
        validateNotBlank(description);
        this.description = description;
    }
    /* METHODS */

    /* Override Methods */
    @Override
    public synchronized String toString() {
        return String.format(
                """
                Category Name: %s
                Category Description: %s
                """,
                this.name, this.description);
    }
    /* Override Methods */

    /* SERIALIZATION */
    @Serial
    private synchronized void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
    }
    /* SERIALIZATION */
}
