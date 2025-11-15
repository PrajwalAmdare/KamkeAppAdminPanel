package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.User;

import java.util.List;
import java.util.Optional;
@Repository
public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> {
    Optional<Manufacturer> findByUsername(String username);

	Optional<Manufacturer> findByMobileNo(String mobileNumber);

	 long countByFlag(boolean flag);

	List<Manufacturer> findByFlag(boolean flag);

	List<Manufacturer> findByFlagOrderByCreatedAtDesc(boolean flag);

	List<Manufacturer> findAllByOrderByCreatedAtDesc();

	boolean existsByMobileNo(String mobileNo);

	boolean existsByMobileNoAndIdNot(String mobileNo, Long userId);
}
