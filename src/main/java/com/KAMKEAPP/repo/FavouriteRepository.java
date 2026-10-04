/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.Favourite;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FavouriteRepository
extends JpaRepository<Favourite, Long> {
    public List<Favourite> findByCustomerIdOrderByCreatedAtDesc(Long var1);

    public Favourite findTopByCustomerIdAndServiceProviderId(Long var1, Long var2);

    public Favourite findTopByCustomerIdAndSellerId(Long var1, Long var2);
}

