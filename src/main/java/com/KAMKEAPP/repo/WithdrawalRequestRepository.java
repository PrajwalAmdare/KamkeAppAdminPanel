package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.model.WithdrawalStatus;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface WithdrawalRequestRepository extends JpaRepository<WithdrawalRequest, Long> {

    List<WithdrawalRequest> findByUserId(Long userId);

    List<WithdrawalRequest> findByUserIdOrderByRequestDateDesc(Long userId);

    Page<WithdrawalRequest> findByUserIdOrderByRequestDateDesc(Long userId, Pageable pageable);

    Page<WithdrawalRequest> findByStatus(WithdrawalStatus status, Pageable pageable);

    long countByStatus(WithdrawalStatus status);

    @Query("SELECT COALESCE(SUM(w.amount), 0) FROM WithdrawalRequest w WHERE w.status = :status")
    BigDecimal sumAmountByStatus(@Param("status") WithdrawalStatus status);

    boolean existsByUserIdAndStatusIn(Long userId, Collection<WithdrawalStatus> statuses);

    Optional<WithdrawalRequest> findByRazorpayPayoutId(String razorpayPayoutId);
}
