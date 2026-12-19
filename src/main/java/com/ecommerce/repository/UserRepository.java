package com.ecommerce.repository;

import com.ecommerce.model.User;
import com.ecommerce.model.enums.UserRole;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends Repository<User, UUID> {
    Optional<User> findByEmail(String email);
    List<User> findByRole(UserRole role);
    boolean existsByEmail(String email);
    Map<UUID, User> getDataSnapshot();
    void restoreData(Map<UUID, User> data);
    User saveIfUnique(User data);
    void updateIfEmailUnique(UUID id, String email);
}
