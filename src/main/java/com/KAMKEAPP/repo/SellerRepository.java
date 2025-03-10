package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.User;

import java.util.Optional;

public interface SellerRepository extends JpaRepository<Seller, Long> {
    Optional<Seller> findByUsername(String username);

	Optional<Seller> findByMobileNo(String mobileNumber);

	Optional<Seller> findByEmailAddress(String emailAddress);

	 long countByFlag(boolean flag);
}
