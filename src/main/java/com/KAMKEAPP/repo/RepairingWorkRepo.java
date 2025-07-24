package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.RepairingWork;

@Repository
public interface RepairingWorkRepo extends JpaRepository<RepairingWork, Long>{

}
