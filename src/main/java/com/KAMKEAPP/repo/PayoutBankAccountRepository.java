package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.PayoutBankAccount;
import com.KAMKEAPP.model.PayoutBankAccountStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayoutBankAccountRepository extends JpaRepository<PayoutBankAccount, Long> {
    Optional<PayoutBankAccount> findByUserId(Long userId);

    Page<PayoutBankAccount> findByStatusOrderBySubmittedAtAsc(PayoutBankAccountStatus status, Pageable pageable);
}
