package com.KAMKEAPP.service;

import com.KAMKEAPP.model.DeviceToken;
import com.KAMKEAPP.model.Notification;
import com.KAMKEAPP.model.ReferralEarning;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.model.WithdrawalStatus;
import com.KAMKEAPP.repo.DeviceTokenRepository;
import com.KAMKEAPP.repo.NotificationRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    
    @Autowired(required = false)
    private FirebasePushService firebasePushService;

    public NotificationService(NotificationRepository notificationRepository,
                               DeviceTokenRepository deviceTokenRepository) {
        this.notificationRepository = notificationRepository;
        this.deviceTokenRepository = deviceTokenRepository;
    }

    public Notification sendNotification(Long userId, String type, String title, String body, String dataJson) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setRole(Role.SERVICE_PROVIDER.name());
        notification.setType(type);
        notification.setTitle(title);
        notification.setBody(body);
        notification.setData(dataJson);
        Notification saved = notificationRepository.save(notification);

        sendPushIfAvailable(userId, title, body);
        return saved;
    }

    public void notifyCommissionCredit(Long partnerUserId, BigDecimal commissionAmount, String referralName) {
        String amountStr = commissionAmount.setScale(2, RoundingMode.HALF_UP).toPlainString();
        String title = "Referral Commission Credited";
        String body = "₹" + amountStr + " referral commission from " + (referralName != null ? referralName : "a referral") + " has been added to your balance.";
        String data = "{\"type\":\"COMMISSION_CREDITED\",\"amount\":" + amountStr + "}";
        sendNotification(partnerUserId, "CREDIT_COMMISSION", title, body, data);
    }

    public void notifyReferralIncome(Long partnerUserId, ReferralEarning earning) {
        notifyCommissionCredit(partnerUserId, earning.getIncomeAmount(), null);
    }

    public void notifyWithdrawal(Long userId, WithdrawalRequest request) {
        String title = request.getStatus() == WithdrawalStatus.FAILED
                ? "Withdrawal Failed" : "Withdrawal Request Received";
        String body = "₹" + request.getAmount() + " withdrawal request status: " + request.getStatus().name();
        String data = "{\"type\":\"WITHDRAWAL_STATUS\",\"requestId\":" + request.getId() + ",\"status\":\"" + request.getStatus().name() + "\"}";
        sendNotification(userId, "WITHDRAWAL_UPDATE", title, body, data);
    }

    public void notifyWithdrawalProcessed(Long userId, BigDecimal amount) {
        String amountStr = amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
        String title = "Payout Processed Successfully";
        String body = "₹" + amountStr + " has been successfully transferred to your bank account via RazorpayX.";
        String data = "{\"type\":\"WITHDRAWAL_PROCESSED\",\"amount\":" + amountStr + "}";
        sendNotification(userId, "WITHDRAWAL_PROCESSED", title, body, data);
    }

    public void notifyWithdrawalReversed(Long userId, BigDecimal amount, String reason) {
        String amountStr = amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
        String title = "Withdrawal Reversal / Refund";
        String body = "₹" + amountStr + " withdrawal failed (" + (reason != null ? reason : "Bank/gateway issue") + ") and was refunded to your balance.";
        String data = "{\"type\":\"WITHDRAWAL_REVERSED\",\"amount\":" + amountStr + "}";
        sendNotification(userId, "WITHDRAWAL_REVERSED", title, body, data);
    }

    public void notifyWindowOpen(Long userId, int startDay, int endDay) {
        String title = "Withdrawal Window Open";
        String body = "Monthly withdrawal window is open now (day " + startDay + " to " + endDay + "). Submit your withdrawal requests!";
        sendNotification(userId, "WINDOW_OPEN", title, body, "{\"type\":\"WINDOW_OPEN\"}");
    }

    public void notifyWindowClosing(Long userId, int endDay) {
        String title = "Withdrawal Window Closing Soon";
        String body = "Reminder: The monthly withdrawal window closes on day " + endDay + " at 23:59 IST. Request your payouts before the deadline!";
        sendNotification(userId, "WINDOW_CLOSING", title, body, "{\"type\":\"WINDOW_CLOSING\"}");
    }

    private void sendPushIfAvailable(Long userId, String title, String body) {
        if (firebasePushService == null || userId == null) {
            return;
        }
        try {
            List<DeviceToken> tokens = deviceTokenRepository.findByUserId(userId);
            if (tokens != null && !tokens.isEmpty()) {
                List<String> tokenStrings = tokens.stream()
                        .map(DeviceToken::getToken)
                        .filter(t -> t != null && !t.trim().isEmpty())
                        .collect(Collectors.toList());
                if (!tokenStrings.isEmpty()) {
                    firebasePushService.send(tokenStrings, title, body);
                }
            }
        } catch (Exception e) {
            log.debug("Push notification could not be sent to user {}: {}", userId, e.getMessage());
        }
    }
}
