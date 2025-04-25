package com.KAMKEAPP.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.KAMKEAPP.model.SellerProduct;

public interface SellerProductRepository extends JpaRepository<SellerProduct, Long> {

	List<SellerProduct> findByUsername(String username);

}
