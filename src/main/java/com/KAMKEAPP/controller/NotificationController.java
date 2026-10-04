/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.model.DeviceToken;
import com.KAMKEAPP.model.Notification;
import com.KAMKEAPP.repo.DeviceTokenRepository;
import com.KAMKEAPP.repo.NotificationRepository;
import com.KAMKEAPP.service.UserService;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/notifications"})
public class NotificationController {
    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private DeviceTokenRepository deviceTokenRepository;

    @GetMapping(value={"/{userId}"})
    public ResponseEntity<ApiResponse> getNotifications(@PathVariable Long userId, @RequestParam String role) {
        try {
            List<Notification> notifications = this.notificationRepository.findByUserIdAndRoleOrderByCreatedAtDesc(userId, role);
            return ResponseEntity.ok(new ApiResponse("success", "Notifications fetched successfully", notifications));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value={"/mark-read/{notificationId}"})
    public ResponseEntity<ApiResponse> markAsRead(@PathVariable Long notificationId) {
        try {
            Notification notification = (Notification)this.notificationRepository.findById(notificationId).orElseThrow(() -> new RuntimeException("Notification not found"));
            notification.setRead(true);
            this.notificationRepository.save(notification);
            return ResponseEntity.ok(new ApiResponse("success", "Notification marked as read", null));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value={"/register-token"})
    public ResponseEntity<ApiResponse> registerToken(@RequestParam Long userId, @RequestParam String token, @RequestParam(required=false) String deviceType) {
        try {
            Optional<DeviceToken> existing = this.deviceTokenRepository.findByToken(token);
            if (existing.isPresent()) {
                DeviceToken dt = existing.get();
                dt.setUserId(userId);
                if (deviceType != null) {
                    dt.setDeviceType(deviceType);
                }
                this.deviceTokenRepository.save(dt);
            } else {
                DeviceToken dt = new DeviceToken(userId, token, deviceType != null ? deviceType : "ANDROID");
                this.deviceTokenRepository.save(dt);
            }
            return ResponseEntity.ok(new ApiResponse("success", "Device token registered successfully", null));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }
}


