package com.KAMKEAPP.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.Brand;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {
    List<Brand> findByBrandName(String brandName);

	List<Brand> findByUsername(String username);
	
	Optional<Brand> getByBrandName(String brandName);
}
