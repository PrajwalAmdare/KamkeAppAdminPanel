package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.InstallationWork;

@Repository
public interface InstallationWorkRepo extends JpaRepository<InstallationWork, Long> {

}
