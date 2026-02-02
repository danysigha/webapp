package com.csye6225.reactive_web_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.csye6225.reactive_web_service.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
