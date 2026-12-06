package com.ecommerce.model;

import com.ecommerce.model.enums.UserRole;

import javax.management.relation.Role;
import java.time.LocalDateTime;
import java.util.UUID;

public abstract class User {
    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String passwordHash;
    private LocalDateTime createdAt;
    private UserRole role;

    public User(String firstName , String lastName , String email , String password, UserRole role) {
        this.id = UUID.randomUUID();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.passwordHash = hashPassword(password);
        this.createdAt = LocalDateTime.now();
        this.role = role;
    }

    private String hashPassword(String password) {
        return password;
    }

    public void updatePassword() {
        // logic
    }

    public UUID getId() { return id; }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() { return lastName; }

    public String getEmail() { return email; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return String.format("This Account Belonging to %s %s", getFirstName(), getLastName());
    }

    public UserRole getRole() {
        return this.role;
    }
}
