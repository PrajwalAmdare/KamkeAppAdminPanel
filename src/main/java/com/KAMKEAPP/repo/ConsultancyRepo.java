package com.KAMKEAPP.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.Consultancy;

@Repository
public interface ConsultancyRepo extends JpaRepository<Consultancy, Long>{

	List<Consultancy> findByProviderFor(String providerFor);

}
