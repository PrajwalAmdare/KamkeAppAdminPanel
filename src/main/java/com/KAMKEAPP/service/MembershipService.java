package com.KAMKEAPP.service;

import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.MembershipInitiation;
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
    private final Clock clock;

    public MembershipService(UserRepository userRepository, MembershipPlanRepository planRepository,
            UserMembershipRepository membershipRepository, AppSettingService appSettingService,
            @Lazy ReferralEarningService referralEarningService, RazorpayGateway razorpayGateway,
            ReferralCodeGenerator referralCodeGenerator, Clock clock) {
        this.userRepository = userRepository;
        this.planRepository = planRepository;
        this.membershipRepository = membershipRepository;
        this.appSettingService = appSettingService;
        this.referralEarningService = referralEarningService;
        this.razorpayGateway = razorpayGateway;
        this.referralCodeGenerator = referralCodeGenerator;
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
            linkFirstReferral(user, referralCode);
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
        MembershipPlan plan = planRepository.findAll().stream()
                .filter(candidate -> candidate.getPlanFor() != null && candidate.getPlanFor().equalsIgnoreCase(user.getRole().name()))
                .filter(candidate -> BigDecimal.valueOf(candidate.getPrice()).compareTo(configuredAmount) == 0)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No active membership plan matches the configured wallet amount."));
            return activate(user, plan);
    }

    @Transactional
    public UserMembership activateWithWallet(Long userId, Long planId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found."));
        MembershipPlan plan = planRepository.findById(planId).orElseThrow(() -> new IllegalArgumentException("Membership plan not found."));
        return activate(user, plan);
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
        membership.setStartDate(start);
        membership.setEndDate(start.plusDays(membership.getPlan().getDurationInDays()));
        membership.setFreeTrial(false);
        membership = membershipRepository.save(membership);

        if (firstPaidActivation) {
            generatePartnerCodeIfEligible(user);
        }
        userRepository.save(user);
        referralEarningService.creditForMembership(membership);
        return membership;
    }

    @Transactional
    public UserMembership onSubscriptionCharged(String subscriptionId, String paymentId) {
        Optional<UserMembership> alreadyProcessed = membershipRepository.findByPaymentId(paymentId);
        if (alreadyProcessed.isPresent()) {
            return alreadyProcessed.get();
        }
        UserMembership subscription = membershipRepository.findBySubscriptionId(subscriptionId)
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

    private UserMembership activate(User user, MembershipPlan plan) {
        boolean firstPaidActivation = !membershipRepository.hasSuccessfulPaidMembership(user.getId());
        if (firstPaidActivation) {
            linkFirstReferral(user, null);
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
        membership.setOrderId("WALLET_" + System.nanoTime());
        membership.setPaymentId("WALLET_" + System.nanoTime());
        membership.setStartDate(start);
        membership.setEndDate(start.plusDays(plan.getDurationInDays()));
        membership.setFreeTrial(false);
        UserMembership savedMembership = membershipRepository.save(membership);

        if (firstPaidActivation) {
            generatePartnerCodeIfEligible(user);
        }
        userRepository.save(user);
        referralEarningService.creditForMembership(savedMembership);
        return savedMembership;
    }

    private void linkFirstReferral(User user, String requestedCode) {
        String code = user.getReferredByCode();
        if (code == null || code.trim().isEmpty()) {
            code = requestedCode;
        }
        if (code == null || code.trim().isEmpty()) {
            throw new ReferralCodeRequiredException("A referral code is required for the first paid membership.");
        }
        code = code.trim().toUpperCase();
        if (!"KAMKEADMIN".equals(code)) {
            User referrer = userRepository.findByReferralCode(code)
                    .orElseThrow(() -> new InvalidReferralCodeException("Invalid referral code."));
            if (user.getId().equals(referrer.getId())
                    || (referrer.getRole() != Role.SERVICE_PROVIDER && referrer.getRole() != Role.ADMIN)) {
                throw new InvalidReferralCodeException("Invalid referral code.");
            }
        }
        user.setReferredByCode(code);
        userRepository.save(user);
    }

    private MembershipPlan resolveActivePlan(User user, BigDecimal monthlyAmount, Long planId) {
        MembershipPlan plan;
        if (planId != null) {
            plan = planRepository.findById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Membership plan not found."));
        } else {
            plan = planRepository.findByPlanFor(user.getRole().name()).stream()
                    .filter(candidate -> candidate.getPlanName() != null && candidate.getPlanName().equalsIgnoreCase("Active Membership"))
                    .filter(candidate -> BigDecimal.valueOf(candidate.getPrice()).compareTo(monthlyAmount) == 0)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No active membership plan matches the configured monthly amount."));
        }
        if (!user.getRole().name().equalsIgnoreCase(plan.getPlanFor())
                || BigDecimal.valueOf(plan.getPrice()).compareTo(monthlyAmount) != 0
                || (plan.getPlanName() != null && plan.getPlanName().equalsIgnoreCase("Free Membership"))) {
            throw new IllegalArgumentException("Selected plan is not the configured active membership plan.");
        }
        return plan;
    }

    private void generatePartnerCodeIfEligible(User user) {
        if (user.getRole() != Role.SERVICE_PROVIDER || (user.getReferralCode() != null && !user.getReferralCode().trim().isEmpty())) {
            return;
        }
        String code;
        do {
            code = referralCodeGenerator.generate();
        } while (userRepository.findByReferralCode(code).isPresent());
        user.setReferralCode(code);
    }
}
