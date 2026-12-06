package com.ecommerce.model;

import com.ecommerce.model.enums.UserRole;

import java.time.LocalDateTime;
import java.util.UUID;

public abstract class User {
    private final UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String passwordHash;
    private final LocalDateTime createdAt;
    private final UserRole role;

    public User(String firstName, String lastName, String email, String password, UserRole role) {
        this.id = UUID.randomUUID();
        /* firstName Validation */
        if (!firstName.isEmpty())
            this.firstName = firstName;
        else
            throw new IllegalArgumentException("firstName must not be empty");
        /* firstName Validation */

        /* lastName Validation */
        if (!lastName.isEmpty())
            this.lastName = lastName;
        else
            throw new IllegalArgumentException("firstName must not be empty");
        /* lastName Validation */

        /* email Validation */
        this.email = email;
        /* email Validation */

        this.passwordHash = hashPassword(password);

        this.createdAt = LocalDateTime.now();


        this.role = role;
    }

    private String hashPassword(String password) {
        /* Logic */
        return password;
    }

    public void updatePassword() {
        /* Logic */
    }

    public UUID getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return String.format("This Account Belonging to %s %s", getFirstName(), getLastName());
    }

    public UserRole getRole() {
        return this.role;
    }
}
