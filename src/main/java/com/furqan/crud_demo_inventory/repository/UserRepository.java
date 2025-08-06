package com.furqan.crud_demo_inventory.repository;

import com.furqan.crud_demo_inventory.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);
    User findByVerificationToken(String token);
}

