package com.KAMKEAPP.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.WorkIsFor;

@Repository
public interface WorkIsForRepo extends JpaRepository<WorkIsFor, Long>{
	
	List<WorkIsFor> findByProviderFor(String providerFor);

}
