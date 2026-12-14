package com.ecommerce.service;

import com.ecommerce.exception.base.BusinessException;
import com.ecommerce.exception.user.UserExistException;
import com.ecommerce.exception.user.UserNotFoundException;
import com.ecommerce.model.User;
import com.ecommerce.model.enums.UserRole;
import com.ecommerce.repository.UserRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserService {
    private final UserRepository userRepository;
    private static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    public UserService(UserRepository userRepository) {
        Objects.requireNonNull(userRepository, "UserRepository must not be null");
        this.userRepository = userRepository;
    }

    /* METHODS */

    /* CREATE & GET USER METHODS */
    public User createUser(User newUser) {
        Objects.requireNonNull(newUser, "User must not be null");
        Optional<User> existedUserById = userRepository.findById(newUser.getId());
        Optional<User> existedUserByEmail = userRepository.findByEmail(newUser.getEmail());
        if (existedUserById.isPresent())
            throw new UserExistException("User exists");
        if (existedUserByEmail.isPresent())
            throw new UserExistException("User Email exists");

        Pattern emailPattern = Pattern.compile(EMAIL_REGEX);
        Matcher emailMatcher = emailPattern.matcher(newUser.getEmail());

        if (emailMatcher.matches())
            return userRepository.save(newUser);
        else throw new BusinessException("Email does not supported");
    }

    public Optional<User> getUserById(UUID userId) {
        Objects.requireNonNull(userId, "UserId must not be null");
        return userRepository.findById(userId);
    }

    public Optional<User> getUserByEmail(String email) {
        Objects.requireNonNull(email, "Email must not be null");
        if (email.isBlank()) throw new IllegalArgumentException("Email must not be empty");
        return userRepository.findByEmail(email);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getUsersByRole(UserRole role) {
        Objects.requireNonNull(role, "Role must not be null");
        return userRepository.findByRole(role);
    }
    /* CREATE & GET USER METHODS */

    /* EDIT USER METHODS */
    public void updateUserName(UUID userId, String firstName, String lastName) {
        Objects.requireNonNull(userId, "UserId must not be null");
        Objects.requireNonNull(firstName, "FirstName must not be null");
        Objects.requireNonNull(lastName, "LastName must not be null");
        if (firstName.isBlank()) throw new IllegalArgumentException("FirstName must not be empty");
        if (lastName.isBlank()) throw new IllegalArgumentException("LastName must not be empty");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        user.updateFirstName(firstName);
        user.updateLastName(lastName);
    }

    public void updateUserEmail(UUID userId, String email) {
        Objects.requireNonNull(email, "Email must not be null");
        Objects.requireNonNull(userId, "UserId must not be null");
        if (email.isBlank()) throw new IllegalArgumentException("Email must not be empty");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        Optional<User> userEmailExist = userRepository.findByEmail(email);

        if (user.getEmail().equalsIgnoreCase(email))
            throw new IllegalArgumentException("This User email is the same as entry email");

        if (userEmailExist.isPresent())
            throw new IllegalArgumentException("This email has been already taken");

        Pattern emailPattern = Pattern.compile(EMAIL_REGEX);
        Matcher emailMatcher = emailPattern.matcher(email);

        if (emailMatcher.matches())
            user.updateEmail(email);
        else throw new BusinessException("Email does not supported");
    }

    public void updateUserPassword(UUID userId, String password) {
        Objects.requireNonNull(password, "Password must not be null");
        Objects.requireNonNull(userId, "UserId must not be null");
        if (password.isBlank()) throw new IllegalArgumentException("Password must not be empty");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        String PASSWORD_REGEX = "^.*(?=.{8,})(?=..*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).*$";
        Pattern passwordPattern = Pattern.compile(PASSWORD_REGEX);
        Matcher passwordMatcher = passwordPattern.matcher(password);

        if (passwordMatcher.matches())
            user.updatePassword(password);
        else throw new BusinessException("Password does not supported");
    }
    /* EDIT USER METHODS */

    /* STATE MANAGEMENT METHODS */
    public boolean emailExists(String email) {
        Objects.requireNonNull(email, "Email must not be null");
        if (email.isBlank()) throw new IllegalArgumentException("Email must not be empty");
        return userRepository.existsByEmail(email);
    }

    public boolean isUserExists(UUID userId) {
        Objects.requireNonNull(userId, "UserId must not be null");
        Optional<User> existingUser = userRepository.findById(userId);
        return existingUser.isPresent();
    }
    /* STATE MANAGEMENT METHODS */

    /* DELETE METHODS */
    public void deleteUser() {
        /* Logic */
    }
    /* DELETE METHODS */

    /* METHODS */
}
