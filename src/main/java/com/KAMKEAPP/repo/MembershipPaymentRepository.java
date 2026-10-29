package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.MembershipPayment;
import com.KAMKEAPP.model.MembershipPaymentSource;
import com.KAMKEAPP.model.MembershipPaymentType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MembershipPaymentRepository extends JpaRepository<MembershipPayment, Long> {

    List<MembershipPayment> findByUserIdOrderByCreatedAtDesc(Long userId);

    Page<MembershipPayment> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Optional<MembershipPayment> findByPaymentId(String paymentId);

    Optional<MembershipPayment> findByOrderId(String orderId);

    List<MembershipPayment> findByType(MembershipPaymentType type);

    List<MembershipPayment> findBySource(MembershipPaymentSource source);

    List<MembershipPayment> findByUserIdAndType(Long userId, MembershipPaymentType type);
}
