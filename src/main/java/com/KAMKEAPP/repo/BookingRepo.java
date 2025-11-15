package com.KAMKEAPP.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.Booking;

@Repository
public interface BookingRepo extends JpaRepository<Booking, Long> {

	List<Booking> findByCustomerId(Long customerId);

	List<Booking> findByProviderId(Long providerId);

	void deleteByProviderId(Long id);

	void deleteByCustomerId(Long id);

}
