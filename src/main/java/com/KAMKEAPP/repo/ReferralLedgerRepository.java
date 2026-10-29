package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.ReferralLedger;
import com.KAMKEAPP.model.ReferralLedgerType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReferralLedgerRepository extends JpaRepository<ReferralLedger, Long> {

    Optional<ReferralLedger> findTopByUserIdOrderByIdDesc(Long userId);

    @Query("SELECT COALESCE(SUM(CASE WHEN l.type = com.KAMKEAPP.model.ReferralLedgerType.CREDIT_COMMISSION OR l.type = com.KAMKEAPP.model.ReferralLedgerType.REVERSAL THEN l.amount ELSE -l.amount END), 0) FROM ReferralLedger l WHERE l.userId = :userId")
    BigDecimal calculateBalance(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(l.amount), 0) FROM ReferralLedger l WHERE l.userId = :userId AND l.type = com.KAMKEAPP.model.ReferralLedgerType.CREDIT_COMMISSION")
    BigDecimal totalCommissionEarned(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(l.amount), 0) FROM ReferralLedger l WHERE l.type = com.KAMKEAPP.model.ReferralLedgerType.CREDIT_COMMISSION")
    BigDecimal totalSystemCommissionPaid();

    boolean existsByUserIdAndMembershipPaymentId(Long userId, Long membershipPaymentId);

    boolean existsByMembershipPaymentId(Long membershipPaymentId);

    boolean existsByMembershipPaymentIdAndType(Long membershipPaymentId, ReferralLedgerType type);

    Optional<ReferralLedger> findByMembershipPaymentIdAndType(Long membershipPaymentId, ReferralLedgerType type);

    Page<ReferralLedger> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<ReferralLedger> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<ReferralLedger> findByUserIdAndType(Long userId, ReferralLedgerType type);

    List<ReferralLedger> findByUserIdAndCreatedAtBetween(Long userId, LocalDateTime start, LocalDateTime end);

    @Query("SELECT COALESCE(SUM(l.amount), 0) FROM ReferralLedger l WHERE l.userId = :userId AND l.sourceUserId = :sourceUserId AND l.type = com.KAMKEAPP.model.ReferralLedgerType.CREDIT_COMMISSION")
    BigDecimal sumCommissionFromSourceUser(@Param("userId") Long userId, @Param("sourceUserId") Long sourceUserId);
}
