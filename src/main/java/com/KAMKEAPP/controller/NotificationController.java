package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.model.DeviceToken;
import com.KAMKEAPP.model.Notification;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.DeviceTokenRepository;
import com.KAMKEAPP.repo.NotificationRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class NotificationController {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DeviceTokenRepository deviceTokenRepository;

    @Autowired(required = false)
    private com.KAMKEAPP.service.UserResolutionService userResolutionService;

    private User resolveUser(Authentication auth, Long userIdParam) {
        if (userResolutionService != null) {
            return userResolutionService.resolveForRequest(auth, userIdParam, null, false);
        }
        if (userIdParam != null) {
            return userRepository.findById(userIdParam)
                    .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userIdParam));
        }
        if (auth != null && auth.getName() != null) {
            return userRepository.findFirstByUsernameOrderByIdDesc(auth.getName())
                    .orElseGet(() -> userRepository.findFirstByMobileNoOrderByIdDesc(auth.getName())
                            .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found: " + auth.getName())));
        }
        throw new IllegalArgumentException("Authentication or userId is required.");
    }

    /**
     * GET /api/notifications
     */
    @GetMapping("/api/notifications")
    public ResponseEntity<ApiResponse> getMyNotifications(
            Authentication auth,
            @RequestParam(required = false) Long userId) {
        try {
            User user = resolveUser(auth, userId);
            List<Notification> list = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
            return ResponseEntity.ok(new ApiResponse("success", "Notifications fetched successfully", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    /**
     * Legacy GET /api/notifications/{userId}?role=
     */
    @GetMapping("/api/notifications/{userId}")
    public ResponseEntity<ApiResponse> getNotificationsByUserId(
            @PathVariable Long userId,
            @RequestParam(required = false) String role) {
        try {
            List<Notification> notifications;
            if (role != null && !role.trim().isEmpty()) {
                notifications = this.notificationRepository.findByUserIdAndRoleOrderByCreatedAtDesc(userId, role);
            } else {
                notifications = this.notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
            }
            return ResponseEntity.ok(new ApiResponse("success", "Notifications fetched successfully", notifications));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    /**
     * PATCH /api/notifications/{id}/read
     */
    @PatchMapping("/api/notifications/{id}/read")
    public ResponseEntity<ApiResponse> patchMarkAsRead(@PathVariable("id") Long notificationId) {
        return markAsRead(notificationId);
    }

    @PostMapping("/api/notifications/mark-read/{notificationId}")
    public ResponseEntity<ApiResponse> markAsRead(@PathVariable Long notificationId) {
        try {
            Notification notification = notificationRepository.findById(notificationId)
                    .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationId));
            notification.setRead(true);
            notification.setReadFlag(true);
            notificationRepository.save(notification);
            return ResponseEntity.ok(new ApiResponse("success", "Notification marked as read", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    /**
     * POST /api/device-token
     */
    @PostMapping("/api/device-token")
    public ResponseEntity<ApiResponse> registerDeviceToken(
            Authentication auth,
            @RequestBody Map<String, Object> body) {
        try {
            Long userId = null;
            if (body.containsKey("userId") && body.get("userId") != null) {
                userId = Long.valueOf(body.get("userId").toString());
            } else if (auth != null) {
                User user = resolveUser(auth, null);
                userId = user.getId();
            }

            if (!body.containsKey("token") || body.get("token") == null) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "Device token is required", null));
            }
            String token = body.get("token").toString().trim();
            String deviceType = body.containsKey("deviceType") && body.get("deviceType") != null
                    ? body.get("deviceType").toString().trim() : "ANDROID";

            return registerTokenInternal(userId, token, deviceType);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping("/api/notifications/register-token")
    public ResponseEntity<ApiResponse> registerToken(
            @RequestParam Long userId,
            @RequestParam String token,
            @RequestParam(required=false) String deviceType) {
        return registerTokenInternal(userId, token, deviceType);
    }

    private ResponseEntity<ApiResponse> registerTokenInternal(Long userId, String token, String deviceType) {
        try {
            Optional<DeviceToken> existing = this.deviceTokenRepository.findByToken(token);
            if (existing.isPresent()) {
                DeviceToken dt = existing.get();
                if (userId != null) {
                    dt.setUserId(userId);
                }
                if (deviceType != null) {
                    dt.setDeviceType(deviceType);
                }
                this.deviceTokenRepository.save(dt);
            } else {
                DeviceToken dt = new DeviceToken(userId, token, deviceType != null ? deviceType : "ANDROID");
                this.deviceTokenRepository.save(dt);
            }
            return ResponseEntity.ok(new ApiResponse("success", "Device token registered successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }
}
