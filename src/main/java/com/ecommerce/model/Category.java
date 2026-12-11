package com.ecommerce.model;

import java.util.UUID;

public final class Category {
    /* FIELDS */
    private final UUID id;
    private String name;
    private String description;
    /* FIELDS */

    /* CONSTRUCTOR */
    public Category(String name, String description) {
        if (name == null || description == null)
            this.returnNullException();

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

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
    /* GETTERS */

    /* METHODS */
    private void validateNotBlank(String str) {
        if (str == null)
            this.returnNullException();

        if (str.isBlank()) {
            throw new IllegalArgumentException("please enter the name");
        }
    }

    public void updateName(String name) {
        if (name == null)
            this.returnNullException();
        validateNotBlank(name);
        this.name = name;
    }

    public void updateDescription(String description) {
        if (description == null)
            this.returnNullException();

        validateNotBlank(description);
        this.description = description;
    }

    private void returnNullException() {
        throw new NullPointerException("Null value is not a valid argument");
    }
    /* METHODS */

    /* Override Methods */

    @Override
    public String toString() {
        return String.format(
                """
                Category Name: %s
                Category Description: %s
                """,
                this.name, this.description);
    }
    /* Override Methods */
}
