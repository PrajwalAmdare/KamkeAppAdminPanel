package com.KAMKEAPP.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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
	
	 // ✅ Distinct service categories
    @Query("SELECT DISTINCT sp.serviceCategory FROM SellerProduct sp WHERE sp.serviceCategory IS NOT NULL")
    List<String> findDistinctServiceCategories();

    // ✅ Distinct categories by serviceCategory
    @Query("SELECT DISTINCT sp.category FROM SellerProduct sp WHERE sp.serviceCategory = :serviceCategory AND sp.category IS NOT NULL")
    List<String> findDistinctCategoriesByServiceCategory(String serviceCategory);

    // ✅ Distinct subcategories by category
    @Query("SELECT DISTINCT sp.subCategory FROM SellerProduct sp WHERE sp.category = :category AND sp.subCategory IS NOT NULL")
    List<String> findDistinctSubCategoriesByCategory(String category);

    @Query("SELECT DISTINCT sp.category FROM SellerProduct sp")
    List<String> getSellerProductCategories();

	List<SellerProduct> findByCategoryIgnoreCase(String category);

	void deleteBySellerId(Long id);

	 @Query("SELECT COUNT(DISTINCT p.seller.id) FROM SellerProduct p WHERE p.brandName = :manufacturerName")
	    long countDistinctSellersByManufacturer(@Param("manufacturerName") String manufacturerName);

	 List<SellerProduct> findByModelNumberIn(List<String> modelNumbers);

	// Total sellers for manufacturer
	 @Query("SELECT COUNT(DISTINCT sp.seller.id) " +
	        "FROM SellerProduct sp " +
	        "WHERE sp.modelNumber IN (" +
	        "  SELECT pit.modelNumber FROM ProductInfoTemplate pit WHERE pit.username = :manufacturerUsername" +
	        ")")
	 Long countSellersByManufacturer(@Param("manufacturerUsername") String manufacturerUsername);

	 // Sellers of specific type for manufacturer
	 @Query("SELECT COUNT(DISTINCT sp.seller.id) " +
	        "FROM SellerProduct sp JOIN sp.seller s " +
	        "WHERE sp.modelNumber IN (" +
	        "  SELECT pit.modelNumber FROM ProductInfoTemplate pit WHERE pit.username = :manufacturerUsername" +
	        ") AND s.sellerType = :sellerType")
	 Long countSellersByType(@Param("manufacturerUsername") String manufacturerUsername, @Param("sellerType") String sellerType);



}
