package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;

import java.util.Optional;
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

	Optional<User> findByMobileNo(String mobileNumber);

	Optional<User> findByUsernameAndRole(String username, Role role);

	Optional<User> findByMobileNoAndRole(String mobileNo, Role role);

	Optional<User> deleteByUsernameAndRole(String username, Role role);

	boolean existsByMobileNoAndRole(String mobileNo, Role role);

}
