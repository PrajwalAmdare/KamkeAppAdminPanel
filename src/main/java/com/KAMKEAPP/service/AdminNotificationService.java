package com.KAMKEAPP.service;

import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.KAMKEAPP.model.DeviceToken;
import com.KAMKEAPP.model.Notification;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.DeviceTokenRepository;
import com.KAMKEAPP.repo.NotificationRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminNotificationService {
    private static final int FCM_MULTICAST_LIMIT = 500;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DeviceTokenRepository deviceTokenRepository;
    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private FirebasePushService firebasePushService;

    @Transactional
    public Map<String, Integer> send(String targetAudience, String title, String message)
            throws FirebaseMessagingException {
        if (targetAudience == null || title == null || message == null
                || targetAudience.trim().isEmpty() || title.trim().isEmpty() || message.trim().isEmpty()) {
            throw new IllegalArgumentException("targetAudience, title, and message are required.");
        }

        Set<Role> targetRoles = resolveTargetRoles(targetAudience);
        List<User> recipients = this.userRepository.findAll().stream()
                .filter(User::isEnabled)
                .filter(user -> user.getRole() != null && targetRoles.contains(user.getRole()))
                .collect(Collectors.toList());
        if (recipients.isEmpty()) {
            throw new IllegalStateException("No active users were found for the selected audience.");
        }

        List<Long> recipientIds = recipients.stream().map(User::getId).collect(Collectors.toList());
        List<DeviceToken> registeredTokens = this.deviceTokenRepository.findByUserIdIn(recipientIds);
        List<DeviceToken> tokens = registeredTokens.stream()
                .filter(token -> token.getToken() != null && !token.getToken().trim().isEmpty())
                .collect(Collectors.toList());
        if (tokens.isEmpty()) {
            throw new IllegalStateException("No registered device tokens were found for the selected audience.");
        }

        int successful = 0;
        int failed = 0;
        for (int start = 0; start < tokens.size(); start += FCM_MULTICAST_LIMIT) {
            List<DeviceToken> batch = tokens.subList(start, Math.min(start + FCM_MULTICAST_LIMIT, tokens.size()));
            List<String> batchTokens = batch.stream().map(DeviceToken::getToken).collect(Collectors.toList());
            BatchResponse response = this.firebasePushService.send(batchTokens, title, message);
            successful += response.getSuccessCount();
            failed += response.getFailureCount();
        }

        List<Notification> notifications = new ArrayList<>();
        Map<Long, Role> roleByUser = new HashMap<>();
        for (User user : recipients) {
            roleByUser.put(user.getId(), user.getRole());
        }
        Set<Long> notifiedUsers = new HashSet<>();
        for (DeviceToken token : tokens) {
            Long userId = token.getUserId();
            Role role = roleByUser.get(userId);
            if (role != null && notifiedUsers.add(userId)) {
                notifications.add(new Notification(userId, role.name(), title, message));
            }
        }
        this.notificationRepository.saveAll(notifications);

        return deliverySummary(notifiedUsers.size(), successful, failed);
    }

    private Set<Role> resolveTargetRoles(String targetAudience) {
        if ("ALL".equalsIgnoreCase(targetAudience.trim())) {
            Set<Role> roles = new HashSet<>();
            Collections.addAll(roles, Role.CUSTOMER, Role.SERVICE_PROVIDER, Role.SELLER, Role.MANUFACTURER);
            return roles;
        }
        try {
            Role role = Role.valueOf(targetAudience.trim().toUpperCase());
            if (role == Role.ADMIN) {
                throw new IllegalArgumentException("Admin accounts are not a valid notification audience.");
            }
            return Collections.singleton(role);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported notification audience: " + targetAudience, e);
        }
    }

    private Map<String, Integer> deliverySummary(int recipients, int successful, int failed) {
        Map<String, Integer> summary = new HashMap<>();
        summary.put("recipients", recipients);
        summary.put("deliveredDevices", successful);
        summary.put("failedDevices", failed);
        return summary;
    }
}
