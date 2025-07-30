package com.KAMKEAPP.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.SpecificRegistrationMaster;
@Repository
public interface SpecificRegistrationMasterRepository extends JpaRepository<SpecificRegistrationMaster, Long> {

	//SpecificRegistrationMaster save(SpecificRegistrationMaster entity);

	List<SpecificRegistrationMaster> findByServiceId(Long serviceId);


}
