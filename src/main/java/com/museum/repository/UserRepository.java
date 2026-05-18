package com.museum.repository;

import com.museum.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    // Перевіряємо чи email вже зареєстрований
    boolean existsByEmail(String email);

    // Перевіряємо чи username вже зайнятий
    boolean existsByUsername(String username);
}
