/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.scheduling.annotation.Scheduled
 *  org.springframework.stereotype.Service
 */
package com.KAMKEAPP.service;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class MembershipExpiryService {
    @Autowired
    private UserMembershipRepository userMembershipRepository;
    @Autowired
    private SellerRepository sellerRepository;
    @Autowired
    private ManufacturerRepository manufacturerRepository;
    @Autowired
    private ServiceProviderRepository serviceProviderRepository;
    @Autowired
    private UserRepository userRepository;

    @Scheduled(cron="0 0 0 * * *")
    public void checkAndExpireMemberships() {
        LocalDate today = LocalDate.now();
        List<UserMembership> expiredMemberships = this.userMembershipRepository.findByStatusIgnoreCaseAndEndDateBefore("ACTIVE", today);
        for (UserMembership membership : expiredMemberships) {
            membership.setStatus("EXPIRED");
            this.userMembershipRepository.save(membership);
            this.disableUserByRole(membership);
        }
    }

    private void disableUserByRole(UserMembership membership) {
        Role role = Role.valueOf(membership.getPlanFor().toUpperCase());
        if (Role.SERVICE_PROVIDER.equals(role)) {
            return;
        }
        Long userId = membership.getUserId();
        Long roleEntityId = membership.getRoleEntityId();
        if (userId != null) {
            this.userRepository.findById(userId).ifPresent(u -> {
                u.setEnabled(false);
                this.userRepository.save(u);
            });
        }
        if (roleEntityId == null) {
            return;
        }
        switch (role) {
            case SELLER: {
                this.sellerRepository.findById(roleEntityId).ifPresent(s -> {
                    s.setFlag(false);
                    this.sellerRepository.save(s);
                });
                break;
            }
            case MANUFACTURER: {
                this.manufacturerRepository.findById(roleEntityId).ifPresent(m -> {
                    m.setFlag(false);
                    this.manufacturerRepository.save(m);
                });
                break;
            }
            case SERVICE_PROVIDER: {
                this.serviceProviderRepository.findById(roleEntityId).ifPresent(sp -> {
                    sp.setFlag(false);
                    this.serviceProviderRepository.save(sp);
                });
                break;
            }
        }
    }
}


