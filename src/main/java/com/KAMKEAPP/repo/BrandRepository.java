/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.Brand;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BrandRepository
extends JpaRepository<Brand, Long> {
    public List<Brand> findByBrandName(String var1);

    public List<Brand> findByUsername(String var1);

    public Optional<Brand> getByBrandName(String var1);
}

