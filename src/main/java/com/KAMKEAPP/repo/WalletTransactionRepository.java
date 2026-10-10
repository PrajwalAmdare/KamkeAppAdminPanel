package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.WalletTransaction;
import com.KAMKEAPP.model.WalletTxType;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {
    boolean existsByUserIdAndTypeAndReferenceId(Long userId, WalletTxType type, Long referenceId);
    boolean existsByUserId(Long userId);
    List<WalletTransaction> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query(value = "SELECT COALESCE(SUM(CASE WHEN type IN ('CREDIT', 'OPENING_BALANCE', 'REFERRAL_INCOME', 'WITHDRAWAL_REFUND') THEN amount ELSE -amount END), 0) FROM wallet_transactions WHERE user_id = :userId", nativeQuery = true)
    BigDecimal currentBalance(@Param("userId") Long userId);
}
