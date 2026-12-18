package com.KAMKEAPP.service;

import com.KAMKEAPP.model.MembershipInitiation;
import com.KAMKEAPP.model.MembershipPaymentSource;
import com.KAMKEAPP.model.MembershipPaymentType;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.PlanInfo;
import com.KAMKEAPP.model.PlanType;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MembershipService {
    private final UserRepository userRepository;
    private final MembershipPlanRepository planRepository;
    private final UserMembershipRepository membershipRepository;
    private final AppSettingService appSettingService;
    private final ReferralEarningService referralEarningService;
    private final RazorpayGateway razorpayGateway;
    private final ReferralCodeGenerator referralCodeGenerator;
    private final PromotionalPartnerService promotionalPartnerService;
    private final ReferralLedgerService referralLedgerService;
    private final Clock clock;

    @Autowired
    public MembershipService(UserRepository userRepository,
                             MembershipPlanRepository planRepository,
                             UserMembershipRepository membershipRepository,
                             AppSettingService appSettingService,
                             @Lazy ReferralEarningService referralEarningService,
                             RazorpayGateway razorpayGateway,
                             ReferralCodeGenerator referralCodeGenerator,
                             PromotionalPartnerService promotionalPartnerService,
                             ReferralLedgerService referralLedgerService,
                             Clock clock) {
        this.userRepository = userRepository;
        this.planRepository = planRepository;
        this.membershipRepository = membershipRepository;
        this.appSettingService = appSettingService;
        this.referralEarningService = referralEarningService;
        this.razorpayGateway = razorpayGateway;
        this.referralCodeGenerator = referralCodeGenerator;
        this.promotionalPartnerService = promotionalPartnerService;
        this.referralLedgerService = referralLedgerService;
        this.clock = clock;
    }

    @Transactional
    public MembershipInitiation initiate(Long userId, String referralCode, int months) {
        return initiate(userId, referralCode, months, null);
    }

    @Transactional
    public MembershipInitiation initiate(Long userId, String referralCode, int months, Long planId) {
        return initiate(userId, referralCode, months, planId, null);
    }

    @Transactional
    public MembershipInitiation initiate(Long userId, String referralCode, int months, Long planId, Role requestedRole) {
        if (months < 1 || months > 12) {
            throw new IllegalArgumentException("Membership duration must be between 1 and 12 months.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        if (requestedRole != null && requestedRole != user.getRole()) {
            throw new IllegalArgumentException("Requested role does not match the user account.");
        }
        boolean firstPaidActivation = !membershipRepository.hasSuccessfulPaidMembership(userId);
        if (firstPaidActivation) {
            promotionalPartnerService.linkFirstReferral(user, referralCode);
        }

        BigDecimal monthlyAmount = appSettingService.getDecimal("active_membership_amount").setScale(2, RoundingMode.HALF_UP);
        MembershipPlan plan = resolveActivePlan(user, monthlyAmount, planId);
        long amountPaise = monthlyAmount.movePointRight(2).longValueExact();
        String paymentId = months == 1
                ? razorpayGateway.createOrder(userId, amountPaise)
                : razorpayGateway.createSubscription(userId, amountPaise, months);

        UserMembership membership = new UserMembership();
        membership.setUserId(userId);
        membership.setRole(user.getRole());
        membership.setPlan(plan);
        membership.setPlanFor(plan.getPlanFor());
        membership.setAmountPaid(monthlyAmount.doubleValue());
        membership.setStatus("PENDING");
        membership.setPaymentType(firstPaidActivation ? MembershipPaymentType.ACTIVATION : MembershipPaymentType.RENEWAL);
        membership.setPaymentSource(MembershipPaymentSource.GATEWAY);
        membership.setFreeTrial(false);
        membership.setBillingMonths(months);
        if (months == 1) {
            membership.setOrderId(paymentId);
        } else {
            membership.setOrderId(paymentId);
            membership.setSubscriptionId(paymentId);
        }
        membershipRepository.save(membership);
        return new MembershipInitiation(months == 1 ? "ORDER" : "SUBSCRIPTION", paymentId,
                membership.getId(), amountPaise, months);
    }

    @Transactional
    public UserMembership activateWithWallet(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found."));
        BigDecimal configuredAmount = appSettingService.getDecimal("active_membership_amount");
        MembershipPlan plan = findMatchingActivePlan(user, configuredAmount)
                .orElseThrow(() -> new IllegalStateException("No active membership plan matches the configured wallet amount."));
        return activate(user, plan, null);
    }

    @Transactional
    public UserMembership activateWithWallet(Long userId, Long planId) {
        return activateWithWallet(userId, planId, null);
    }

    @Transactional
    public UserMembership activateWithWallet(Long userId, Long planId, String referralCode) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found."));
        MembershipPlan plan = planRepository.findById(planId).orElseThrow(() -> new IllegalArgumentException("Membership plan not found."));
        validateActivePlanForWallet(user, plan);
        return activate(user, plan, referralCode);
    }

    public BigDecimal getPlanAmount(Long planId) {
        MembershipPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Membership plan not found."));
        return BigDecimal.valueOf(plan.getPrice());
    }

    @Transactional
    public UserMembership onPaymentConfirmed(Long userId, Long membershipId) {
        return onPaymentConfirmed(userId, membershipId, "CONFIRMED_" + membershipId);
    }

    @Transactional
    public UserMembership onPaymentConfirmed(Long userId, Long membershipId, String paymentId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        UserMembership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new IllegalArgumentException("Membership not found."));
        if (!userId.equals(membership.getUserId())) {
            throw new IllegalArgumentException("Membership does not belong to this user.");
        }
        if ("ACTIVE".equalsIgnoreCase(membership.getStatus()) && paymentId.equals(membership.getPaymentId())) {
            return membership;
        }

        boolean firstPaidActivation = !membershipRepository.hasSuccessfulPaidMembership(userId);
        LocalDate start = LocalDate.now(clock);
        Optional<UserMembership> latest = membershipRepository
                .findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(userId, user.getRole(), "ACTIVE");
        if (latest.isPresent() && latest.get().getEndDate() != null && latest.get().getEndDate().isAfter(start)) {
            start = latest.get().getEndDate();
        }
        membership.setStatus("ACTIVE");
        membership.setPaymentId(paymentId);
        membership.setPaymentType(firstPaidActivation ? MembershipPaymentType.ACTIVATION : MembershipPaymentType.RENEWAL);
        membership.setPaymentSource(MembershipPaymentSource.GATEWAY);
        membership.setStartDate(start);
        membership.setEndDate(start.plusDays(membership.getPlan().getDurationInDays()));
        membership.setFreeTrial(false);
        membership = membershipRepository.save(membership);

        if (firstPaidActivation) {
            promotionalPartnerService.assignReferralCodeIfEligible(user, membership);
        }
        userRepository.save(user);

        // Credit commission to upline referrer
        referralEarningService.creditForMembership(membership);
        return membership;
    }

    @Transactional
    public UserMembership onSubscriptionCharged(String subscriptionId, String paymentId) {
        Optional<UserMembership> alreadyProcessed = membershipRepository.findFirstByPaymentIdOrderByIdDesc(paymentId);
        if (!alreadyProcessed.isPresent()) {
            alreadyProcessed = membershipRepository.findByPaymentId(paymentId);
        }
        if (alreadyProcessed.isPresent()) {
            return alreadyProcessed.get();
        }
        Optional<UserMembership> subOpt = membershipRepository.findFirstBySubscriptionIdOrderByIdDesc(subscriptionId);
        if (!subOpt.isPresent()) {
            subOpt = membershipRepository.findBySubscriptionId(subscriptionId);
        }
        UserMembership subscription = subOpt
                .orElseThrow(() -> new IllegalArgumentException("Membership subscription not found."));
        if (paymentId.equals(subscription.getPaymentId())) {
            return subscription;
        }
        if (subscription.getPaymentId() == null) {
            return onPaymentConfirmed(subscription.getUserId(), subscription.getId(), paymentId);
        }

        UserMembership renewal = new UserMembership();
        renewal.setUserId(subscription.getUserId());
        renewal.setRole(subscription.getRole());
        renewal.setPlan(subscription.getPlan());
        renewal.setPlanFor(subscription.getPlanFor());
        renewal.setAmountPaid(subscription.getAmountPaid());
        renewal.setStatus("PENDING");
        renewal.setPaymentType(MembershipPaymentType.RENEWAL);
        renewal.setPaymentSource(MembershipPaymentSource.GATEWAY);
        renewal.setFreeTrial(false);
        renewal.setOrderId(subscriptionId + "_" + paymentId);
        UserMembership savedRenewal = membershipRepository.save(renewal);
        return onPaymentConfirmed(renewal.getUserId(), savedRenewal.getId(), paymentId);
    }

    public PlanInfo currentPlan(Long userId) {
        Optional<UserMembership> activeMembership = membershipRepository.findActive(userId);
        if (!activeMembership.isPresent()) {
            return new PlanInfo(PlanType.FREE, null);
        }
        return new PlanInfo(PlanType.ACTIVE, activeMembership.get().getEndDate());
    }

    private UserMembership activate(User user, MembershipPlan plan, String referralCode) {
        boolean firstPaidActivation = !membershipRepository.hasSuccessfulPaidMembership(user.getId());
        if (firstPaidActivation) {
            promotionalPartnerService.linkFirstReferral(user, referralCode);
        }
        LocalDate start = LocalDate.now(clock);
        UserMembership latest = membershipRepository
                .findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(user.getId(), user.getRole(), "ACTIVE")
                .orElse(null);
        if (latest != null && latest.getEndDate() != null && latest.getEndDate().isAfter(start)) {
            start = latest.getEndDate();
        }

        UserMembership membership = new UserMembership();
        membership.setUserId(user.getId());
        membership.setRole(user.getRole());
        membership.setPlan(plan);
        membership.setPlanFor(plan.getPlanFor());
        membership.setStatus("ACTIVE");
        membership.setAmountPaid(plan.getPrice());
        membership.setPaymentType(firstPaidActivation ? MembershipPaymentType.ACTIVATION : MembershipPaymentType.RENEWAL);
        membership.setPaymentSource(MembershipPaymentSource.REFERRAL_BALANCE);
        membership.setOrderId("WALLET_" + System.nanoTime());
        membership.setPaymentId("WALLET_" + System.nanoTime());
        membership.setStartDate(start);
        membership.setEndDate(start.plusDays(plan.getDurationInDays()));
        membership.setFreeTrial(false);
        UserMembership savedMembership = membershipRepository.save(membership);

        // Debit the referral ledger with row-level locking
        referralLedgerService.debitMembership(user.getId(), savedMembership.getId(), BigDecimal.valueOf(plan.getPrice()));

        if (firstPaidActivation) {
            promotionalPartnerService.assignReferralCodeIfEligible(user, savedMembership);
        }
        userRepository.save(user);

        // Default: membership paid from referral balance generates commission for upline
        referralEarningService.creditForMembership(savedMembership);
        return savedMembership;
    }

    private MembershipPlan resolveActivePlan(User user, BigDecimal monthlyAmount, Long planId) {
        MembershipPlan plan;
        if (planId != null) {
            plan = planRepository.findById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Membership plan not found."));
        } else {
            plan = findMatchingActivePlan(user, monthlyAmount)
                    .orElseThrow(() -> new IllegalStateException("No active membership plan matches the configured monthly amount."));
        }
        if (!isPlanAvailableForRole(plan, user.getRole())
                || BigDecimal.valueOf(plan.getPrice()).compareTo(monthlyAmount) != 0
                || isFreeMembershipPlan(plan)) {
            throw new IllegalArgumentException("Selected plan is not the configured active membership plan.");
        }
        return plan;
    }

    private Optional<MembershipPlan> findMatchingActivePlan(User user, BigDecimal configuredAmount) {
        if (user == null || user.getRole() == null) {
            return Optional.empty();
        }
        Optional<MembershipPlan> roleSpecific = planRepository.findByPlanFor(user.getRole().name()).stream()
                .filter(candidate -> !isFreeMembershipPlan(candidate))
                .filter(candidate -> candidate.getPlanName() != null && candidate.getPlanName().equalsIgnoreCase("Active Membership"))
                .filter(candidate -> BigDecimal.valueOf(candidate.getPrice()).compareTo(configuredAmount) == 0)
                .findFirst();
        if (roleSpecific.isPresent()) {
            return roleSpecific;
        }
        Optional<MembershipPlan> allRoles = planRepository.findByPlanFor("ALL").stream()
                .filter(candidate -> !isFreeMembershipPlan(candidate))
                .filter(candidate -> candidate.getPlanName() != null && candidate.getPlanName().equalsIgnoreCase("Active Membership"))
                .filter(candidate -> BigDecimal.valueOf(candidate.getPrice()).compareTo(configuredAmount) == 0)
                .findFirst();
        if (allRoles.isPresent()) {
            return allRoles;
        }
        return planRepository.findAll().stream()
                .filter(candidate -> isPlanAvailableForRole(candidate, user.getRole()))
                .filter(candidate -> !isFreeMembershipPlan(candidate))
                .filter(candidate -> BigDecimal.valueOf(candidate.getPrice()).compareTo(configuredAmount) == 0)
                .findFirst();
    }

    private void validateActivePlanForWallet(User user, MembershipPlan plan) {
        if (!isPlanAvailableForRole(plan, user.getRole())
                || isFreeMembershipPlan(plan)
                || plan.getPrice() <= 0) {
            throw new IllegalArgumentException("Selected plan is not available as a paid membership for this user role.");
        }
    }

    private boolean isPlanAvailableForRole(MembershipPlan plan, Role role) {
        return plan != null
                && plan.getPlanFor() != null
                && role != null
                && (role.name().equalsIgnoreCase(plan.getPlanFor()) || "ALL".equalsIgnoreCase(plan.getPlanFor()));
    }

    private boolean isFreeMembershipPlan(MembershipPlan plan) {
        return plan != null && plan.getPlanName() != null && plan.getPlanName().equalsIgnoreCase("Free Membership");
    }
}
