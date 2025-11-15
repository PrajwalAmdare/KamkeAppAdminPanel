package com.KAMKEAPP.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.UserMembership;

public interface UserMembershipRepository extends JpaRepository<UserMembership, Long> {
    Optional<UserMembership> findByOrderId(String orderId);
    boolean existsByUserIdAndRole(Long userId, Role role);
	Optional<UserMembership> findTopByUserIdAndRoleOrderByIdDesc(Long id, Role role);
	Optional<UserMembership> findByPaymentId(String paymentId);
}
