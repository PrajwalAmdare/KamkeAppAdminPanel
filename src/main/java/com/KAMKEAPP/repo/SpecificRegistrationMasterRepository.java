package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;


import com.KAMKEAPP.model.SpecificRegistrationMaster;

public interface SpecificRegistrationMasterRepository extends JpaRepository<SpecificRegistrationMaster, Long> {

	SpecificRegistrationMaster save(SpecificRegistrationMaster entity);


}
