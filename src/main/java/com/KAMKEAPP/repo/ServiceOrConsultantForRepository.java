package com.KAMKEAPP.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.ServiceOrConsultantFor;

@Repository
public interface ServiceOrConsultantForRepository extends JpaRepository<ServiceOrConsultantFor, Long> {

	List<ServiceOrConsultantFor> findByTypeOfProfessionId(Long typeId);
	
}

