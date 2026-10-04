/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerProduct;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SellerProductRepository
extends JpaRepository<SellerProduct, Long> {
    public List<SellerProduct> findByUsername(String var1);

    public Optional<SellerProduct> findBySellerAndModelNumber(Seller var1, String var2);

    public List<SellerProduct> findByBrandNameIgnoreCase(String var1);

    public List<SellerProduct> findBySellerAndModelNumberIn(Seller var1, List<String> var2);

    public List<SellerProduct> findBySellerId(Long var1);

    @Query(value="SELECT s.brandName, COUNT(DISTINCT s.seller.id) FROM SellerProduct s WHERE s.brandName IS NOT NULL GROUP BY s.brandName")
    public List<Object[]> countSellersByBrand();

    @Query(value="SELECT DISTINCT sp.serviceCategory FROM SellerProduct sp WHERE sp.serviceCategory IS NOT NULL")
    public List<String> findDistinctServiceCategories();

    @Query(value="SELECT DISTINCT sp.category FROM SellerProduct sp WHERE sp.serviceCategory = :serviceCategory AND sp.category IS NOT NULL")
    public List<String> findDistinctCategoriesByServiceCategory(@Param("serviceCategory") String var1);

    @Query(value="SELECT DISTINCT sp.subCategory FROM SellerProduct sp WHERE sp.category = :category AND sp.subCategory IS NOT NULL")
    public List<String> findDistinctSubCategoriesByCategory(@Param("category") String var1);

    @Query(value="SELECT DISTINCT sp.category FROM SellerProduct sp")
    public List<String> getSellerProductCategories();

    public List<SellerProduct> findByCategoryIgnoreCase(String var1);

    public void deleteBySellerId(Long var1);

    public void deleteByBrandNameIgnoreCase(String var1);

    @Query(value="SELECT COUNT(DISTINCT p.seller.id) FROM SellerProduct p WHERE p.brandName = :manufacturerName")
    public long countDistinctSellersByManufacturer(@Param(value="manufacturerName") String var1);

    public List<SellerProduct> findByModelNumberIn(List<String> var1);

    @Query(value="SELECT COUNT(DISTINCT sp.seller.id) FROM SellerProduct sp WHERE sp.modelNumber IN (  SELECT pit.modelNumber FROM ProductInfoTemplate pit WHERE pit.username = :manufacturerUsername)")
    public Long countSellersByManufacturer(@Param(value="manufacturerUsername") String var1);

    @Query(value="SELECT COUNT(DISTINCT sp.seller.id) FROM SellerProduct sp JOIN sp.seller s WHERE sp.modelNumber IN (  SELECT pit.modelNumber FROM ProductInfoTemplate pit WHERE pit.username = :manufacturerUsername) AND s.sellerType = :sellerType")
    public Long countSellersByType(@Param(value="manufacturerUsername") String var1, @Param(value="sellerType") String var2);
}

