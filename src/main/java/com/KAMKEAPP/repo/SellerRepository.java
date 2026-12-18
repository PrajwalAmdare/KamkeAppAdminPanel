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
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SellerRepository
extends JpaRepository<Seller, Long> {
    public Optional<Seller> findByUsername(String var1);

    public Optional<Seller> findFirstByUsernameOrderByIdDesc(String username);

    public Optional<Seller> findByMobileNo(String var1);

    public Optional<Seller> findFirstByMobileNoOrderByIdDesc(String mobileNo);

    public long countByFlag(boolean var1);

    public Optional<Seller> findByEmail(String var1);

    public List<Seller> findByFlag(boolean var1);

    public List<Seller> findByFlagOrderByCreatedAtDesc(boolean var1);

    public List<Seller> findAllByOrderByCreatedAtDesc();

    public boolean existsByMobileNo(String var1);

    public boolean existsByMobileNoAndIdNot(String var1, Long var2);

    @Query(value="SELECT s.address, COUNT(DISTINCT s.id) AS sellerCount FROM Seller s JOIN s.products sp WHERE sp.modelNumber IN (  SELECT pit.modelNumber FROM ProductInfoTemplate pit WHERE pit.username = :manufacturerUsername) GROUP BY s.address ORDER BY sellerCount ASC")
    public List<Object[]> findAreasWithSellerCountForManufacturer(@Param(value="manufacturerUsername") String var1);
}

