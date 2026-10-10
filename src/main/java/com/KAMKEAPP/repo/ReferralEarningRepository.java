package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.ReferralEarning;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReferralEarningRepository extends JpaRepository<ReferralEarning, Long> {
    boolean existsByMembershipId(Long membershipId);
    List<ReferralEarning> findByReferrerUserIdOrderByEarnedAtDesc(Long referrerUserId);
    List<ReferralEarning> findByReferrerCodeOrderByEarnedAtDesc(String referrerCode);
}
