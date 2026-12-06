package com.ecommerce.model;

import java.util.UUID;

public final class Category {
    /* FIELDS */
    private UUID id;
    private String name;
    private String description;
    /* FIELDS */

    /* CONSTRUCTOR */
    public Category(UUID id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }
    /* CONSTRUCTOR */

    /* METHODS */
    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    private void isEmpty(String str) {
        if (str.isEmpty()) {
            throw new IllegalArgumentException("please enter the name");
        }
    }

    public void updateName(String name) {
        isEmpty(name);
        this.name = name;
    }

    public void updateDescription(String description) {
        isEmpty(description);
        this.description = description;
    }
    /* METHODS */
}
