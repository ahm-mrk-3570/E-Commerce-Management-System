package com.ecommerce.model;

import com.ecommerce.model.enums.UserRole;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public abstract class User {
    /* FIELDS */
    private final UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String passwordHash;
    private final LocalDateTime createdAt;
    private final UserRole role;
    /* FIELDS */

    /* CONSTRUCTOR */
    public User(String firstName, String lastName, String email, String password, UserRole role) {
        if (firstName == null || lastName == null || email == null ||
                password == null || role == null)
            this.returnNullException();

        this.id = UUID.randomUUID();
        /* firstName Validation */
        if (!firstName.isBlank())
            this.firstName = firstName;
        else
            throw new IllegalArgumentException("firstName must not be empty");
        /* firstName Validation */

        /* lastName Validation */
        if (!lastName.isBlank())
            this.lastName = lastName;
        else
            throw new IllegalArgumentException("lastName must not be empty");
        /* lastName Validation */

        /* email Validation */
        this.email = email;
        /* email Validation */

        this.passwordHash = hashPassword(password);

        this.createdAt = LocalDateTime.now();
        this.role = role;
    }
    /* CONSTRUCTOR */

    /* GETTERS */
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

    public UserRole getRole() {
        return this.role;
    }
    /* GETTERS */

    /* METHODS */
    private String hashPassword(String password) {
        /* Logic */
        return password;
    }

    public void updateFirstName(String newFirstName) {
        Objects.requireNonNull(newFirstName, "FirstName must not be null");
        if (newFirstName.isBlank()) throw new IllegalArgumentException("FirstName must not be empty");
        this.firstName = newFirstName;
    }

    public void updateLastName(String newLastName) {
        Objects.requireNonNull(newLastName, "LastName must not be null");
        if (newLastName.isBlank()) throw new IllegalArgumentException("LastName must not be empty");
        this.firstName = newLastName;
    }

    public void updateEmail(String email) {
        Objects.requireNonNull(email, "Email must not be null");
        if (email.isBlank()) throw new IllegalArgumentException("Email must not be empty");
        this.email = email;
    }

    public void updatePassword(String password) {
        this.passwordHash = hashPassword(password);
    }

    @Override
    public String toString() {
        return String.format("This Account Belonging to %s %s", getFirstName(), getLastName());
    }

    private void returnNullException() {
        throw new NullPointerException("Null value is not a valid argument");
    }
    /* METHODS */
}
