package com.KAMKEAPP.service;

import com.KAMKEAPP.model.Notification;
import com.KAMKEAPP.model.ReferralEarning;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.repo.NotificationRepository;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void notifyReferralIncome(Long partnerUserId, ReferralEarning earning) {
        String amount = earning.getIncomeAmount().setScale(2, RoundingMode.HALF_UP).toPlainString();
        Notification notification = new Notification(partnerUserId, Role.SERVICE_PROVIDER.name(),
                "Referral income credited", "INR " + amount + " referral income has been added to your wallet.");
        notificationRepository.save(notification);
    }

    public void notifyWithdrawal(Long userId, WithdrawalRequest request) {
        String title = request.getStatus() == com.KAMKEAPP.model.WithdrawalStatus.FAILED
                ? "Withdrawal failed" : "Withdrawal request received";
        String message = "INR " + request.getAmount() + " withdrawal status: " + request.getStatus().name();
        notificationRepository.save(new Notification(userId, Role.SERVICE_PROVIDER.name(), title, message));
    }
}
