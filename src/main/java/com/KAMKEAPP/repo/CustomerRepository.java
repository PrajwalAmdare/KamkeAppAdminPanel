package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.User;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUsername(String username);

	Optional<Customer> findByMobileNo(String mobileNumber);
}
