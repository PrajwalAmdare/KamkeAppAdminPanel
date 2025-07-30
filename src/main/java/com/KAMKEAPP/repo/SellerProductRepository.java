package com.KAMKEAPP.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerProduct;
@Repository

public interface SellerProductRepository extends JpaRepository<SellerProduct, Long> {

	List<SellerProduct> findByUsername(String username);

	Optional<SellerProduct> findBySellerAndModelNumber(Seller seller, String modelNumber);

	List<SellerProduct> findByBrandNameIgnoreCase(String brand);

	List<SellerProduct> findBySellerAndModelNumberIn(Seller seller, List<String> models);

	List<SellerProduct> findBySellerId(Long sellerId);

}
