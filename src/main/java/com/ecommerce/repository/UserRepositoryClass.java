package com.ecommerce.repository;

import com.ecommerce.exception.user.UserExistException;
import com.ecommerce.exception.user.UserNotFoundException;
import com.ecommerce.model.User;
import com.ecommerce.model.enums.UserRole;

import java.util.*;

public class UserRepositoryClass implements UserRepository {
    private final Map<UUID, User> users = new HashMap<>();

    @Override
    public synchronized Map<UUID, User> getDataSnapshot() {
        return Map.copyOf(users);
    }

    @Override
    public synchronized void restoreData(Map<UUID, User> data) {
        Objects.requireNonNull(data, "User data must not be null");

        if (data.values().stream().anyMatch(Objects::isNull)
                || data.keySet().stream().anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Some data are null in this MAP");

        data.forEach((uuid, user) -> {
            if (!uuid.equals(user.getId()))
                throw new IllegalArgumentException("Data is broken");
        });

        List<String> emails = new ArrayList<>();

        data.values().forEach(user -> {
            emails.add(user.getEmail().toLowerCase(Locale.ROOT));
        });

        List<String> emailsWithoutRepeat = emails.stream().distinct().toList();

        if (emailsWithoutRepeat.size() != emails.size())
            throw new IllegalArgumentException("Some emails are duplicate");

        users.clear();
        this.users.putAll(data);
    }

    @Override
    public synchronized User saveIfUnique(User newUser) {
        Objects.requireNonNull(newUser, "User must not be null");
        Optional<User> existedUserById = this.findById(newUser.getId());
        Optional<User> existedUserByEmail = this.findByEmail(newUser.getEmail());

        if (existedUserById.isPresent())
            throw new UserExistException("User exists");
        if (existedUserByEmail.isPresent())
            throw new UserExistException("User Email exists");

        this.save(newUser);

        return newUser;
    }

    @Override
    public synchronized void updateIfEmailUnique(UUID userId, String email) {
        Objects.requireNonNull(email, "Email must not be null");
        Objects.requireNonNull(userId, "UserId must not be null");
        if (email.isBlank()) throw new IllegalArgumentException("Email must not be empty");

        User user = this.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        Optional<User> userEmailExist = this.findByEmail(email);

        if (user.getEmail().equalsIgnoreCase(email))
            throw new IllegalArgumentException("This User email is the same as entry email");

        if (userEmailExist.isPresent())
            throw new IllegalArgumentException("This email has been already taken");

        user.updateEmail(email);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        Objects.requireNonNull(email, "Email must not be null");
        if (email.isBlank()) throw new IllegalArgumentException("Email must not be empty");
        Map<UUID, User> users = getDataSnapshot();
        return users
                .values()
                .stream()
                .filter(user -> user.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public List<User> findByRole(UserRole role) {
        Objects.requireNonNull(role, "Role must not be null");
        Map<UUID, User> users = getDataSnapshot();
        return users.values().stream().filter(user -> user.getRole().equals(role)).toList();
    }

    @Override
    public boolean existsByEmail(String email) {
        Objects.requireNonNull(email, "Email must not be null");
        if (email.isBlank()) throw new IllegalArgumentException("Email must not be empty");
        Map<UUID, User> users = getDataSnapshot();
        return users
                .values()
                .stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(email));
    }

    @Override
    public synchronized User save(User user) {
        Objects.requireNonNull(user, "User must not be null");
        users.put(user.getId(), user);
        return user;
    }

    @Override
    public synchronized Optional<User> findById(UUID userId) {
        Objects.requireNonNull(userId, "UserId must not be null");
        return Optional.ofNullable(users.get(userId));
    }

    @Override
    public List<User> findAll() {
        Map<UUID, User> users = getDataSnapshot();
        return users.values().stream().toList();
    }

    @Override
    public synchronized void deleteById(UUID userId) {
        Objects.requireNonNull(userId, "UserId must not be null");
        users.remove(userId);
    }
}
