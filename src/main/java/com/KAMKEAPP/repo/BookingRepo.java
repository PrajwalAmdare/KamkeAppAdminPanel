/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.transaction.Transactional
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Modifying
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.Booking;
import java.util.List;
import javax.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepo
extends JpaRepository<Booking, Long> {
    public List<Booking> findByCustomerId(Long var1);

    public List<Booking> findByProviderId(Long var1);

    public void deleteByProviderId(Long var1);

    public void deleteByCustomerId(Long var1);

    public List<Booking> findByServiceId(Long var1);

    @Modifying
    @Transactional
    @Query(value="DELETE FROM booking WHERE quote_request_id IN (SELECT id FROM quote_request WHERE service_id = :serviceId)", nativeQuery=true)
    public void deleteByQuoteRequestServiceId(@Param(value="serviceId") Long var1);

    public void deleteByServiceId(Long var1);
}

