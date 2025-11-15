package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.DTOs.ServiceProviderStatsDTO;
import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;

import java.util.List;
import java.util.Optional;
@Repository
public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Long> {
    Optional<ServiceProvider> findByUsername(String username);

	Optional<ServiceProvider> findByMobileNo(String mobileNumber);

	List<ServiceProvider> findByFlag(boolean flag);

	 long countByFlag(boolean flag);

	List<ServiceProvider> findByFlagOrderByCreatedAtDesc(boolean flag);

	List<ServiceProvider> findAllByOrderByCreatedAtDesc();

	boolean existsByMobileNo(String mobileNo);

	boolean existsByMobileNoAndIdNot(String mobileNo, Long userId);

	
}
