package com.example.sda.myleaf.myleaf.repository;

import com.example.sda.myleaf.myleaf.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);
}