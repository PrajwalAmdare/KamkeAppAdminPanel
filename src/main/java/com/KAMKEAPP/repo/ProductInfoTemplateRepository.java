/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.ProductInfoTemplate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductInfoTemplateRepository
extends JpaRepository<ProductInfoTemplate, Long> {
    public List<ProductInfoTemplate> findByUsername(String var1);

    public List<ProductInfoTemplate> findByBrandName(String var1);

    public List<ProductInfoTemplate> findByBrandNameAndUsername(String var1, String var2);

    public boolean deleteProductById(Long var1);

    public void deleteByUsername(String var1);

    public void deleteByBrandNameIgnoreCase(String var1);
}

