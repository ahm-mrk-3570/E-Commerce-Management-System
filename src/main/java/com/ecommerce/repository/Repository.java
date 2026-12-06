package com.ecommerce.repository;

import java.util.List;
import java.util.Optional;

public interface Repository<T, ID> {
    void save(T type);

    Optional<T> findByID(ID id);

    List<T> findAll();

    void deleteById(ID id);
}
