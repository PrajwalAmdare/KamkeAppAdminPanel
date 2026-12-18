/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.Manufacturer;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ManufacturerRepository
extends JpaRepository<Manufacturer, Long> {
    public Optional<Manufacturer> findByUsername(String var1);

    public Optional<Manufacturer> findFirstByUsernameOrderByIdDesc(String username);

    public Optional<Manufacturer> findByMobileNo(String var1);

    public Optional<Manufacturer> findFirstByMobileNoOrderByIdDesc(String mobileNo);

    public long countByFlag(boolean var1);

    public List<Manufacturer> findByFlag(boolean var1);

    public List<Manufacturer> findByFlagOrderByCreatedAtDesc(boolean var1);

    public List<Manufacturer> findAllByOrderByCreatedAtDesc();

    public boolean existsByMobileNo(String var1);

    public boolean existsByMobileNoAndIdNot(String var1, Long var2);
}

