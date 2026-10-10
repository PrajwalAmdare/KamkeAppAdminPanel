/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.TestOtpConfig;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestOtpConfigRepository
extends JpaRepository<TestOtpConfig, Long> {
    public Optional<TestOtpConfig> findByMobileNoAndRoleIgnoreCaseAndActiveTrue(String mobileNo, String role);
}

