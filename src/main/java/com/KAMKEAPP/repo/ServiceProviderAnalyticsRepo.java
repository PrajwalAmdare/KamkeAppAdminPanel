/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.ServiceProviderAnalyticsEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServiceProviderAnalyticsRepo
extends JpaRepository<ServiceProviderAnalyticsEvent, Long> {
    @Query(value="SELECT COUNT(e) FROM ServiceProviderAnalyticsEvent e WHERE e.serviceProvider.username = :username AND e.eventType = :eventType")
    public Long countEventsByType(@Param(value="username") String var1, @Param(value="eventType") ServiceProviderAnalyticsEvent.EventType var2);

    public void deleteByServiceProviderId(Long var1);
}

