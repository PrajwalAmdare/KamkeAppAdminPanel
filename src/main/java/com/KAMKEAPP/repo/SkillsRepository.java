package com.KAMKEAPP.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.Skills;

@Repository
public interface SkillsRepository extends JpaRepository<Skills, Long> {

	List<Skills> findByServiceId(Long serviceId);
	
}

