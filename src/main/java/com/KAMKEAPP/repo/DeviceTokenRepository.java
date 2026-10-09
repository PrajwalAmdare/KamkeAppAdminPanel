/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.DeviceToken;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeviceTokenRepository
extends JpaRepository<DeviceToken, Long> {
    public Optional<DeviceToken> findByToken(String var1);

    public List<DeviceToken> findByUserId(Long var1);

    public List<DeviceToken> findByUserIdIn(List<Long> userIds);
}
