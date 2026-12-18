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
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserMembershipRepository
extends JpaRepository<UserMembership, Long> {
    public Optional<UserMembership> findByOrderId(String var1);

    public Optional<UserMembership> findFirstByOrderIdOrderByIdDesc(String orderId);

    public boolean existsByUserIdAndRole(Long var1, Role var2);

    public Optional<UserMembership> findTopByUserIdAndRoleOrderByIdDesc(Long var1, Role var2);

    public Optional<UserMembership> findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(Long var1, Role var2, String var3);

    public Optional<UserMembership> findByPaymentId(String var1);

    public Optional<UserMembership> findFirstByPaymentIdOrderByIdDesc(String paymentId);

    public Optional<UserMembership> findBySubscriptionId(String subscriptionId);

    public Optional<UserMembership> findFirstBySubscriptionIdOrderByIdDesc(String subscriptionId);

    public boolean existsByMobileNoAndRole(String var1, Role var2);

    public List<UserMembership> findByStatusIgnoreCaseAndEndDateBefore(String var1, LocalDate var2);

    @Modifying
    @Query("delete from UserMembership m where m.userId = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    @Query("select case when count(m) > 0 then true else false end from UserMembership m where m.userId = :userId and upper(m.status) = 'ACTIVE' and (m.endDate is null or m.endDate >= CURRENT_DATE)")
    boolean hasActiveMembership(@Param("userId") Long userId);

    @Query("select case when count(m) > 0 then true else false end from UserMembership m where m.userId = :userId and m.freeTrial = false and m.paymentId is not null")
    boolean hasSuccessfulPaidMembership(@Param("userId") Long userId);

    @Query("select m from UserMembership m where m.userId = :userId and m.freeTrial = false and upper(m.status) = 'ACTIVE' and m.amountPaid > 0 and m.endDate >= CURRENT_DATE and m.id = (select max(m2.id) from UserMembership m2 where m2.userId = :userId and m2.freeTrial = false and upper(m2.status) = 'ACTIVE' and m2.amountPaid > 0 and m2.endDate >= CURRENT_DATE)")
    Optional<UserMembership> findActive(@Param("userId") Long userId);

    List<UserMembership> findByUserIdOrderByIdDesc(Long userId);

    List<UserMembership> findByStartDateBetween(LocalDate startDate, LocalDate endDate);
}

