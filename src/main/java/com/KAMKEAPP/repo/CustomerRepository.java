package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.User;

import java.util.List;
import java.util.Optional;
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUsername(String username);

	Optional<Customer> findByMobileNo(String mobileNumber);

	List<Customer> findAllByOrderByCreatedAtDesc();

	boolean existsByMobileNo(String mobileNo);

	boolean existsByMobileNoAndIdNot(String mobileNo, Long userId);
}
