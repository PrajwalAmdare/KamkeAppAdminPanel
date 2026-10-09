/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.scheduling.annotation.Scheduled
 *  org.springframework.stereotype.Service
 */
package com.KAMKEAPP.service;

import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.repo.UserMembershipRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class MembershipExpiryService {
    @Autowired
    private UserMembershipRepository userMembershipRepository;

    @Scheduled(cron="0 0 0 * * *")
    public void checkAndExpireMemberships() {
        LocalDate today = LocalDate.now();
        List<UserMembership> expiredMemberships = this.userMembershipRepository.findByStatusIgnoreCaseAndEndDateBefore("ACTIVE", today);
        for (UserMembership membership : expiredMemberships) {
            if (membership.getPlan() != null && "Free Membership".equalsIgnoreCase(membership.getPlan().getPlanName())) {
                membership.setEndDate(null);
                this.userMembershipRepository.save(membership);
                continue;
            }
            membership.setStatus("EXPIRED");
            this.userMembershipRepository.save(membership);
        }
    }
}
