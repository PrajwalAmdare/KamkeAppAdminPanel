package com.KAMKEAPP.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.Expertise;

@Repository
public interface ExpertiseRepository extends JpaRepository<Expertise, Long> {

	List<Expertise> findByServiceId(Long serviceId);
	
}
