package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.KAMKEAPP.model.SellerType;

public interface SellerTypeRepository extends JpaRepository<SellerType, Long> {

	SellerType save(SellerType entity);

}
