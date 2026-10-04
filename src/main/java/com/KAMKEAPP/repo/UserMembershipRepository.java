/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.UserMembership;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserMembershipRepository
extends JpaRepository<UserMembership, Long> {
    public Optional<UserMembership> findByOrderId(String var1);

    public boolean existsByUserIdAndRole(Long var1, Role var2);

    public Optional<UserMembership> findTopByUserIdAndRoleOrderByIdDesc(Long var1, Role var2);

    public Optional<UserMembership> findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(Long var1, Role var2, String var3);

    public Optional<UserMembership> findByPaymentId(String var1);

    public boolean existsByMobileNoAndRole(String var1, Role var2);

    public List<UserMembership> findByStatusIgnoreCaseAndEndDateBefore(String var1, LocalDate var2);
}

