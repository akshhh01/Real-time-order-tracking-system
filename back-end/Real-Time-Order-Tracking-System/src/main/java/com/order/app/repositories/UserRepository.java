package com.order.app.repositories;
import org.springframework.data.jpa.repository.JpaRepository;

import com.order.app.model.User;

import java.util.Optional;
import com.order.app.enums.Role;
import java.util.List;



public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByRole(Role role);
    List<User> findByRole(Role role);
}
