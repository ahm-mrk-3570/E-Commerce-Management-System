package com.ecommerce.model;

import com.ecommerce.exception.base.BusinessException;
import com.ecommerce.model.enums.UserRole;
import com.ecommerce.util.Identifiable;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class User implements Serializable, Identifiable {
    @Serial
    private static final long serialVersionUID = 12L;

    /* FIELDS */
    private final UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String passwordHash;
    private final LocalDateTime createdAt;
    private final UserRole role;
    private static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String PASSWORD_REGEX = "^.*(?=.{8,})(?=..*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).*$";
    /* FIELDS */

    /* CONSTRUCTOR */
    public User(String firstName, String lastName, String email, String password, UserRole role) {
        Objects.requireNonNull(firstName, "FirstName must not be null");
        Objects.requireNonNull(lastName, "LastName must not be null");
        Objects.requireNonNull(email, "Email must not be null");
        Objects.requireNonNull(password, "Password must not be null");
        Objects.requireNonNull(role, "Role must not be null");

        if (firstName.isBlank()) throw new IllegalArgumentException("firstName must not be empty");
        if (lastName.isBlank()) throw new IllegalArgumentException("lastName must not be empty");

        Pattern pattern = Pattern.compile(EMAIL_REGEX);
        Matcher matcher = pattern.matcher(email);

        if (matcher.matches())
            this.email = email;
        else throw new IllegalArgumentException("Email format doesnt supported");

        Pattern passwordPattern = Pattern.compile(PASSWORD_REGEX);
        Matcher passwordMatcher = passwordPattern.matcher(password);

        if (passwordMatcher.matches())
            this.passwordHash = hashPassword(password);
        else throw new BusinessException("Password does not supported");

        this.id = UUID.randomUUID();
        this.firstName = firstName;
        this.lastName = lastName;
        this.createdAt = LocalDateTime.now();
        this.role = role;
    }
    /* CONSTRUCTOR */

    /* GETTERS */
    public UUID getId() {
        return id;
    }

    public synchronized String getFirstName() {
        return firstName;
    }

    public synchronized String getLastName() {
        return lastName;
    }

    public synchronized String getEmail() {
        return email;
    }

    public synchronized String getPasswordHash() {
        return passwordHash;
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

    public synchronized void updateFirstName(String newFirstName) {
        Objects.requireNonNull(newFirstName, "FirstName must not be null");
        if (newFirstName.isBlank()) throw new IllegalArgumentException("FirstName must not be empty");
        this.firstName = newFirstName;
    }

    public synchronized void updateLastName(String newLastName) {
        Objects.requireNonNull(newLastName, "LastName must not be null");
        if (newLastName.isBlank()) throw new IllegalArgumentException("LastName must not be empty");
        this.lastName = newLastName;
    }

    public synchronized void updateEmail(String email) {
        Objects.requireNonNull(email, "Email must not be null");
        if (email.isBlank()) throw new IllegalArgumentException("Email must not be empty");

        Pattern pattern = Pattern.compile(EMAIL_REGEX);
        Matcher matcher = pattern.matcher(email);

        if (matcher.matches())
            this.email = email;
        else throw new IllegalArgumentException("Email format doesnt supported");
    }

    public synchronized void updatePassword(String password) {
        Objects.requireNonNull(password, "Password must not be null");
        Pattern passwordPattern = Pattern.compile(PASSWORD_REGEX);
        Matcher passwordMatcher = passwordPattern.matcher(password);

        if (passwordMatcher.matches())
            this.passwordHash = hashPassword(password);
        else throw new BusinessException("Password does not supported");
    }

    @Override
    public synchronized String toString() {
        return String.format("This Account Belonging to %s %s", getFirstName(), getLastName());
    }
    /* METHODS */

    /* SERIALIZATION */
    @Serial
    private synchronized void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
    }
    /* SERIALIZATION */
}
