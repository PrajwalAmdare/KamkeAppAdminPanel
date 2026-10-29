package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.ReferralEarning;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReferralEarningRepository extends JpaRepository<ReferralEarning, Long> {
    boolean existsByMembershipId(Long membershipId);

    List<ReferralEarning> findByReferrerUserIdOrderByEarnedAtDesc(Long referrerUserId);

    List<ReferralEarning> findByReferrerCodeOrderByEarnedAtDesc(String referrerCode);

    List<ReferralEarning> findByReferrerCodeAndReferredUserId(String referrerCode, Long referredUserId);

    @Query("SELECT COALESCE(SUM(r.incomeAmount), 0) FROM ReferralEarning r WHERE UPPER(r.status) = 'PAID'")
    BigDecimal sumTotalPaidIncome();

    @Query("SELECT COALESCE(SUM(r.incomeAmount), 0) FROM ReferralEarning r WHERE r.referrerCode = :code AND UPPER(r.status) = 'PAID'")
    BigDecimal sumIncomeByReferrerCode(@Param("code") String code);
}
