/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.MembershipPlan;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MembershipPlanRepository
extends JpaRepository<MembershipPlan, Long> {
    public List<MembershipPlan> findByPlanFor(String var1);

    public Optional<MembershipPlan> findFirstByPlanName(String var1);

    public Optional<MembershipPlan> findFirstByPlanNameAndPlanFor(String var1, String var2);
}

