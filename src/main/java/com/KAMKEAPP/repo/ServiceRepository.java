package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceProvider;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {

	List<Service> findByProviderFor(String providerFor);

	Service findByServiceProviderUsername(String username);

	Optional<Service> findByServiceProvider(ServiceProvider serviceProvider);
	
	Optional<Service> findByServiceProviderIdAndProviderFor(Long providerId, String providerFor);

	List<Service> findByServiceProvider_Username(String username);

	void deleteByServiceProviderId(Long id);


}
