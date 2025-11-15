package com.KAMKEAPP.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.KAMKEAPP.model.QuoteRequest;

public interface QuoteRequestRepository extends JpaRepository<QuoteRequest,Long> {

	 // ✅ Returns QuoteRequest list, not Customer
    List<QuoteRequest> findByCustomerId(Long customerId);

    List<QuoteRequest> findByServiceProviderId(Long providerId);

	void deleteByServiceProviderId(Long id);

	void deleteByCustomerId(Long id);

}
