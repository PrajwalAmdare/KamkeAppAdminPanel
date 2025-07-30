package com.KAMKEAPP.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.InstallationWork;
import com.KAMKEAPP.model.WorkIsFor;

@Repository
public interface InstallationWorkRepo extends JpaRepository<InstallationWork, Long> {

	List<InstallationWork> findByProviderFor(String providerFor);

}
