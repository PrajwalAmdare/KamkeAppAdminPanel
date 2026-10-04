/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.WithdrawalRequest;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WithdrawalRequestRepository
extends JpaRepository<WithdrawalRequest, Long> {
    public List<WithdrawalRequest> findByUserId(Long var1);
}

