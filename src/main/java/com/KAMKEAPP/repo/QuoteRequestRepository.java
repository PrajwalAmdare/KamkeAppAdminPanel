/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.transaction.Transactional
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Modifying
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.QuoteRequest;
import java.util.List;
import javax.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuoteRequestRepository
extends JpaRepository<QuoteRequest, Long> {
    public List<QuoteRequest> findByCustomerId(Long var1);

    public List<QuoteRequest> findByServiceProviderId(Long var1);

    public void deleteByServiceProviderId(Long var1);

    public void deleteByCustomerId(Long var1);

    public List<QuoteRequest> findByServiceId(Long var1);

    @Modifying
    @Transactional
    @Query(value="DELETE FROM QuoteRequest qr WHERE qr.service.id = :serviceId")
    public void deleteByServiceId(@Param(value="serviceId") Long var1);

    @Modifying
    @Transactional
    @Query(value="DELETE FROM quote_request_workisfor WHERE quote_request_id IN (SELECT id FROM quote_request WHERE service_id = :serviceId)", nativeQuery=true)
    public void deleteWorkisforByServiceId(@Param(value="serviceId") Long var1);

    @Modifying
    @Transactional
    @Query(value="DELETE FROM quote_request_installation WHERE quote_request_id IN (SELECT id FROM quote_request WHERE service_id = :serviceId)", nativeQuery=true)
    public void deleteInstallationByServiceId(@Param(value="serviceId") Long var1);

    @Modifying
    @Transactional
    @Query(value="DELETE FROM quote_request_repairing WHERE quote_request_id IN (SELECT id FROM quote_request WHERE service_id = :serviceId)", nativeQuery=true)
    public void deleteRepairingByServiceId(@Param(value="serviceId") Long var1);

    @Modifying
    @Transactional
    @Query(value="DELETE FROM quote_request_consultant WHERE quote_request_id IN (SELECT id FROM quote_request WHERE service_id = :serviceId)", nativeQuery=true)
    public void deleteConsultantByServiceId(@Param(value="serviceId") Long var1);

    @Modifying
    @Transactional
    @Query(value="DELETE FROM quote_request_extra_charges WHERE quote_request_id IN (SELECT id FROM quote_request WHERE service_id = :serviceId)", nativeQuery=true)
    public void deleteExtraChargesByServiceId(@Param(value="serviceId") Long var1);
}

