package com.KAMKEAPP.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.ProductInfoTemplate;
@Repository
public interface ProductInfoTemplateRepository extends JpaRepository<ProductInfoTemplate, Long> {


	List<ProductInfoTemplate> findByUsername(String username);

	List<ProductInfoTemplate> findByBrandName(String brandName);  //--Brand--

	List<ProductInfoTemplate> findByBrandNameAndUsername(String brandName, String username);

	boolean deleteProductById(Long productId);

	void deleteByUsername(String username);
	
}
