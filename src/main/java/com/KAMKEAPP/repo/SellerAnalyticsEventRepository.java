/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerAnalyticsEvent;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SellerAnalyticsEventRepository
extends JpaRepository<SellerAnalyticsEvent, Long> {
    public long countBySellerAndEventTypeAndTimestampBetween(Seller var1, SellerAnalyticsEvent.EventType var2, LocalDateTime var3, LocalDateTime var4);

    public long countBySellerAndEventType(Seller var1, SellerAnalyticsEvent.EventType var2);

    @Query(value="SELECT e.product, COUNT(e) as cnt FROM SellerAnalyticsEvent e WHERE e.seller = :seller AND e.eventType = :eventType AND e.timestamp BETWEEN :start AND :end GROUP BY e.product ORDER BY cnt DESC")
    public List<Object[]> findTopProductsByViews(@Param(value="seller") Seller var1, @Param(value="eventType") SellerAnalyticsEvent.EventType var2, @Param(value="start") LocalDateTime var3, @Param(value="end") LocalDateTime var4);

    @Query(value="SELECT e.product, COUNT(e) as cnt FROM SellerAnalyticsEvent e WHERE e.seller = :seller AND e.eventType = :eventType GROUP BY e.product ORDER BY cnt DESC")
    public List<Object[]> findTopSearchedProduct(@Param(value="seller") Seller var1, @Param(value="eventType") SellerAnalyticsEvent.EventType var2);

    @Query(value="SELECT COUNT(DISTINCT e.customerId) FROM SellerAnalyticsEvent e WHERE e.seller = :seller AND e.eventType = :eventType")
    public long countDistinctProfileViewers(@Param(value="seller") Seller var1, @Param(value="eventType") SellerAnalyticsEvent.EventType var2);

    @Query(value="SELECT e.product, COUNT(e) as cnt FROM SellerAnalyticsEvent e WHERE e.seller.id = :sellerId AND e.eventType = :eventType GROUP BY e.product ORDER BY cnt DESC")
    public List<Object[]> findTopSearchedProducts(@Param(value="sellerId") Long var1, @Param(value="eventType") SellerAnalyticsEvent.EventType var2);

    @Query(value="SELECT COUNT(DISTINCT e.customerId) FROM SellerAnalyticsEvent e WHERE e.seller.id = :sellerId AND e.eventType = :eventType")
    public long countDistinctProfileViewers(@Param(value="sellerId") Long var1, @Param(value="eventType") SellerAnalyticsEvent.EventType var2);

    public void deleteBySellerId(Long var1);

    public void deleteByProductSellerId(Long var1);
}

