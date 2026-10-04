/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.RecentView;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RecentViewRepository
extends JpaRepository<RecentView, Long> {
    public List<RecentView> findByCustomerIdOrderByViewedAtDesc(Long var1);

    public RecentView findTopByCustomerIdAndServiceProviderId(Long var1, Long var2);

    public RecentView findTopByCustomerIdAndSellerId(Long var1, Long var2);
}

