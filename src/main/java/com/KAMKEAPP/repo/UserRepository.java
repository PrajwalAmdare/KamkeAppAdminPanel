package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.KAMKEAPP.model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

	Optional<User> findByMobileNo(String mobileNumber);
}
