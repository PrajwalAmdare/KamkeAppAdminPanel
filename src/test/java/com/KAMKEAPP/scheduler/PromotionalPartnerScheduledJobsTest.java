package com.KAMKEAPP.scheduler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PromotionalPartnerScheduledJobsTest {

    private PromotionalPartnerScheduledJobs jobs;
    private UserRepository userRepository;
    private UserMembershipRepository membershipRepository;
    private AppSettingService appSettingService;
    private NotificationService notificationService;
    private ReferralLedgerService referralLedgerService;
    private PushNotificationCampaignRepository campaignRepository;
    private AdminPartnerService adminPartnerService;

    @BeforeEach
    void setUp() throws Exception {
        jobs = new PromotionalPartnerScheduledJobs();
        userRepository = mock(UserRepository.class);
        membershipRepository = mock(UserMembershipRepository.class);
        appSettingService = mock(AppSettingService.class);
        notificationService = mock(NotificationService.class);
        referralLedgerService = mock(ReferralLedgerService.class);
        campaignRepository = mock(PushNotificationCampaignRepository.class);
        adminPartnerService = mock(AdminPartnerService.class);

        injectField("userRepository", userRepository);
        injectField("membershipRepository", membershipRepository);
        injectField("appSettingService", appSettingService);
        injectField("notificationService", notificationService);
        injectField("referralLedgerService", referralLedgerService);
        injectField("campaignRepository", campaignRepository);
        injectField("adminPartnerService", adminPartnerService);
    }

    private void injectField(String fieldName, Object value) throws Exception {
        Field f = PromotionalPartnerScheduledJobs.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(jobs, value);
    }

    @Test
    @DisplayName("remindSlotOpen notifies active promotional partners")
    void testRemindSlotOpen() {
        when(appSettingService.getInt("withdrawal_start_day")).thenReturn(1);
        when(appSettingService.getInt("withdrawal_end_day")).thenReturn(5);

        User partner = new User();
        partner.setId(101L);
        partner.setRole(Role.SERVICE_PROVIDER);

        when(userRepository.findByRole(Role.SERVICE_PROVIDER)).thenReturn(Collections.singletonList(partner));
        when(membershipRepository.hasActiveMembership(101L)).thenReturn(true);

        jobs.remindSlotOpen();

        verify(notificationService).notifyWindowOpen(101L, 1, 5);
    }

    @Test
    @DisplayName("remindSlotClosing notifies active partners having sufficient balance")
    void testRemindSlotClosing() {
        when(appSettingService.getInt("withdrawal_end_day")).thenReturn(5);
        when(appSettingService.getDecimal("min_withdrawal")).thenReturn(new BigDecimal("100.00"));

        User partner = new User();
        partner.setId(201L);
        partner.setRole(Role.SERVICE_PROVIDER);

        when(userRepository.findByRole(Role.SERVICE_PROVIDER)).thenReturn(Collections.singletonList(partner));
        when(membershipRepository.hasActiveMembership(201L)).thenReturn(true);
        when(referralLedgerService.getAvailableBalance(201L)).thenReturn(new BigDecimal("250.00"));

        jobs.remindSlotClosing();

        verify(notificationService).notifyWindowClosing(201L, 5);
    }

    @Test
    @DisplayName("dispatchScheduledPushCampaigns triggers adminPartnerService for due campaigns")
    void testDispatchScheduledPushCampaigns() {
        PushNotificationCampaign campaign = new PushNotificationCampaign();
        campaign.setId(99L);
        campaign.setStatus("SCHEDULED");
        campaign.setScheduledTime(LocalDateTime.now(ZoneId.of("Asia/Kolkata")).minusMinutes(5));

        when(campaignRepository.findByStatus("SCHEDULED")).thenReturn(Collections.singletonList(campaign));

        jobs.dispatchScheduledPushCampaigns();

        verify(adminPartnerService).dispatchCampaignNow(campaign);
    }
}
