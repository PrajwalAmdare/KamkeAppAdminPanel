package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.User;

import java.util.Optional;

public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> {
    Optional<Manufacturer> findByUsername(String username);

	Optional<Manufacturer> findByMobileNo(String mobileNumber);

	 long countByFlag(boolean flag);
}
