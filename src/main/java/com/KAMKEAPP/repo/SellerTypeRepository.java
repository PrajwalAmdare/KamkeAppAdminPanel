package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.SellerType;
@Repository
public interface SellerTypeRepository extends JpaRepository<SellerType, Long> {

	SellerType save(SellerType entity);

}
