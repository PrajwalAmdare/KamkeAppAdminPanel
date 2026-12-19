package com.KAMKEAPP.scheduler;

import com.KAMKEAPP.model.PushNotificationCampaign;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.PushNotificationCampaignRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.service.AdminPartnerService;
import com.KAMKEAPP.service.AppSettingService;
import com.KAMKEAPP.service.NotificationService;
import com.KAMKEAPP.service.ReferralLedgerService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;






@Component
public class PromotionalPartnerScheduledJobs {
    private static final Logger log = LoggerFactory.getLogger(PromotionalPartnerScheduledJobs.class);
    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserMembershipRepository membershipRepository;

    @Autowired
    private AppSettingService appSettingService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ReferralLedgerService referralLedgerService;

    @Autowired
    private PushNotificationCampaignRepository campaignRepository;

    @Autowired
    private AdminPartnerService adminPartnerService;

    /**
     * 1. Withdrawal Slot Open Reminder:
     * Triggers on day 1 of every month at 09:00 IST.
     */
    @Scheduled(cron = "0 0 9 1 * *", zone = "Asia/Kolkata")
    public void remindSlotOpen() {
        int startDay = appSettingService.getInt("withdrawal_start_day");
        int endDay = appSettingService.getInt("withdrawal_end_day");
        if (startDay < 1) startDay = 1;
        if (endDay < startDay) endDay = 5;

        log.info("Sending Promotional Partner slot-open reminders for slot days {}-{}", startDay, endDay);

        List<User> partners = userRepository.findByRole(Role.SERVICE_PROVIDER);
        for (User partner : partners) {
            try {
                if (membershipRepository.hasActiveMembership(partner.getId())) {
                    notificationService.notifyWindowOpen(partner.getId(), startDay, endDay);
                }
            } catch (Exception e) {
                log.warn("Failed sending slot-open reminder to user {}: {}", partner.getId(), e.getMessage());
            }
        }
    }

    /**
     * 2. Withdrawal Slot Closing Reminder:
     * Triggers on day 4 and 5 of every month at 18:00 IST.
     */
    @Scheduled(cron = "0 0 18 4,5 * *", zone = "Asia/Kolkata")
    public void remindSlotClosing() {
        int endDay = appSettingService.getInt("withdrawal_end_day");
        if (endDay < 1) endDay = 5;

        BigDecimal minWithdrawal = appSettingService.getDecimal("min_withdrawal");
        log.info("Sending Promotional Partner slot-closing reminders before deadline day {}", endDay);

        List<User> partners = userRepository.findByRole(Role.SERVICE_PROVIDER);
        for (User partner : partners) {
            try {
                if (membershipRepository.hasActiveMembership(partner.getId())) {
                    BigDecimal balance = referralLedgerService.getAvailableBalance(partner.getId());
                    if (balance.compareTo(minWithdrawal != null ? minWithdrawal : BigDecimal.ZERO) >= 0) {
                        notificationService.notifyWindowClosing(partner.getId(), endDay);
                    }
                }
            } catch (Exception e) {
                log.warn("Failed sending slot-closing reminder to user {}: {}", partner.getId(), e.getMessage());
            }
        }
    }

    /**
     * 3. Scheduled Push Campaigns Dispatcher:
     * Runs every minute to dispatch campaigns where scheduledAt <= now.
     */
    @Scheduled(cron = "0 * * * * *")
    public void dispatchScheduledPushCampaigns() {
        try {
            List<PushNotificationCampaign> scheduled = campaignRepository.findByStatus("SCHEDULED");
            if (scheduled.isEmpty()) {
                return;
            }

            LocalDateTime now = LocalDateTime.now(IST_ZONE);
            for (PushNotificationCampaign campaign : scheduled) {
                if (campaign.getScheduledAt() == null || !campaign.getScheduledAt().isAfter(now)) {
                    log.info("Dispatching scheduled push campaign id: {}", campaign.getId());
                    adminPartnerService.dispatchCampaignNow(campaign);
                }
            }
        } catch (Exception e) {
            log.error("Error executing scheduled push campaign job: {}", e.getMessage());
        }
    }
}
