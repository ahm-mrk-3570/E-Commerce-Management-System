package com.ecommerce.repository;

import com.ecommerce.model.User;
import com.ecommerce.model.enums.UserRole;

import java.util.*;

public class UserRepositoryClass implements UserRepository {
    private final Map<UUID, User> users = new HashMap<>();

    @Override
    public Map<UUID, User> getDataSnapshot() {
        return Map.copyOf(users);
    }

    @Override
    public void restoreData(Map<UUID, User> data) {
        Objects.requireNonNull(data, "User data must not be null");
        users.clear();
        this.users.putAll(data);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        Objects.requireNonNull(email, "Email must not be null");
        if (email.isBlank()) throw new IllegalArgumentException("Email must not be empty");
        return users
                .values()
                .stream()
                .filter(user -> user.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public List<User> findByRole(UserRole role) {
        Objects.requireNonNull(role, "Role must not be null");
        return users.values().stream().filter(user -> user.getRole().equals(role)).toList();
    }

    @Override
    public boolean existsByEmail(String email) {
        Objects.requireNonNull(email, "Email must not be null");
        if (email.isBlank()) throw new IllegalArgumentException("Email must not be empty");
        return users
                .values()
                .stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(email));
    }

    @Override
    public User save(User user) {
        Objects.requireNonNull(user, "User must not be null");
        users.put(user.getId(), user);
        return user;
    }

    @Override
    public Optional<User> findById(UUID userId) {
        Objects.requireNonNull(userId, "UserId must not be null");
        return Optional.ofNullable(users.get(userId));
    }

    @Override
    public List<User> findAll() {
        return users.values().stream().toList();
    }

    @Override
    public void deleteById(UUID userId) {
        Objects.requireNonNull(userId, "UserId must not be null");
        users.remove(userId);
    }
}
