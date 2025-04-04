package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;

import java.util.List;
import java.util.Optional;

public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Long> {
    Optional<ServiceProvider> findByUsername(String username);

	Optional<ServiceProvider> findByMobileNo(String mobileNumber);

	List<ServiceProvider> findByFlag(boolean flag);

	 long countByFlag(boolean flag);
	 
	// New method to filter by typeOfProfession
	    List<ServiceProvider> findByProviderFor(String providerFor);
	
}
