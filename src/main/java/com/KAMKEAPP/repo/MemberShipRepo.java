package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.MemberShip;

@Repository
public interface MemberShipRepo extends JpaRepository<MemberShip, Long>{

}
