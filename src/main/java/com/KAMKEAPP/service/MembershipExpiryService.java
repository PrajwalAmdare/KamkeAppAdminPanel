package com.KAMKEAPP.service;

import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.repo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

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

    // Runs every day at midnight
    @Scheduled(cron = "0 0 0 * * *")  // Every day at 00:00
    public void checkAndExpireMemberships() {
        LocalDate today = LocalDate.now();

        // Get all expired memberships
     
        List<UserMembership> expiredMemberships =
            userMembershipRepository.findAll().stream()
                .filter(m -> "ACTIVE".equalsIgnoreCase(m.getStatus()) && m.getEndDate().isBefore(today))
                .collect(Collectors.toList());


        for (UserMembership membership : expiredMemberships) {
            membership.setStatus("EXPIRED");
            userMembershipRepository.save(membership);
            disableUserByRole(membership);
        }
    }

    private void disableUserByRole(UserMembership membership) {
        Role role = Role.valueOf(membership.getPlanFor().toUpperCase());
        Long userId = membership.getUserId();

        switch (role) {
            case SELLER:
                sellerRepository.findById(userId).ifPresent(s -> {
                    s.setFlag(false);
                    sellerRepository.save(s);
                });
                break;

            case MANUFACTURER:
                manufacturerRepository.findById(userId).ifPresent(m -> {
                    m.setFlag(false);
                    manufacturerRepository.save(m);
                });
                break;

            case SERVICE_PROVIDER:
                serviceProviderRepository.findById(userId).ifPresent(sp -> {
                    sp.setFlag(false);
                    serviceProviderRepository.save(sp);
                });
                break;

            default:
                // No action for other roles
                break;
        }
    }

}
