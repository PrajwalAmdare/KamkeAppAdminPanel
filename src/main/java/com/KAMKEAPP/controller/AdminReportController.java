/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.format.annotation.DateTimeFormat
 *  org.springframework.format.annotation.DateTimeFormat$ISO
 *  org.springframework.http.ResponseEntity
 *  org.springframework.security.access.prepost.PreAuthorize
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.model.Notification;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.repo.NotificationRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/admin/reports"})
@PreAuthorize(value="hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
public class AdminReportController {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserMembershipRepository userMembershipRepository;
    @Autowired
    private NotificationRepository notificationRepository;

    @GetMapping(value={"/members-summary"})
    public ResponseEntity<ApiResponse> getMembersSummary() {
        try {
            List<User> allUsers = this.userRepository.findAll();
            long total = allUsers.size();
            long active = 0L;
            long inactive = 0L;
            for (User u : allUsers) {
                Optional<UserMembership> mem = this.userMembershipRepository.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(u.getId(), u.getRole(), "ACTIVE");
                if (mem.isPresent() && mem.get().getEndDate() != null && !mem.get().getEndDate().isBefore(LocalDate.now())) {
                    ++active;
                    continue;
                }
                ++inactive;
            }
            HashMap<String, Long> summary = new HashMap<String, Long>();
            summary.put("total", total);
            summary.put("active", active);
            summary.put("inactive", inactive);
            return ResponseEntity.ok(new ApiResponse("success", "Members summary fetched successfully", summary));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value={"/referrals/{code}"})
    public ResponseEntity<ApiResponse> getReferralsByCode(@PathVariable String code) {
        try {
            List<Map<String, Object>> users = this.userRepository.findByReferredByCode(code).stream()
                    .map(user -> {
                        HashMap<String, Object> result = new HashMap<String, Object>();
                        result.put("id", user.getId());
                        result.put("username", user.getUsername());
                        result.put("role", user.getRole());
                        return result;
                    })
                    .collect(Collectors.toList());
            return ResponseEntity.ok(new ApiResponse("success", "Referred users fetched successfully", users));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value={"/revenue"})
    public ResponseEntity<ApiResponse> getRevenueReport(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            List<UserMembership> allPayments = this.userMembershipRepository.findAll().stream().filter(m -> "ACTIVE".equalsIgnoreCase(m.getStatus()) && m.getStartDate() != null).collect(Collectors.toList());
            if (startDate != null && endDate != null) {
                allPayments = allPayments.stream().filter(m -> !m.getStartDate().isBefore(startDate) && !m.getStartDate().isAfter(endDate)).collect(Collectors.toList());
            }
            double totalRevenue = allPayments.stream().mapToDouble(m -> m.getPlan() != null ? m.getPlan().getPrice() : 0.0).sum();
            HashMap<String, Number> response = new HashMap<String, Number>();
            response.put("totalRevenue", totalRevenue);
            response.put("transactions", allPayments.size());
            return ResponseEntity.ok(new ApiResponse("success", "Revenue report fetched successfully", response));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value={"/notifications/custom"})
    public ResponseEntity<ApiResponse> sendCustomNotification(@RequestParam(required=false) Long targetUserId, @RequestParam String title, @RequestParam String message) {
        try {
            if (targetUserId != null) {
                User user = (User)this.userRepository.findById(targetUserId).orElseThrow(() -> new RuntimeException("User not found"));
                Notification notif = new Notification(targetUserId, user.getRole().name(), title, message);
                this.notificationRepository.save(notif);
            } else {
                List<User> allUsers = this.userRepository.findAll();
                List<Notification> notifs = allUsers.stream().map(u -> new Notification(u.getId(), u.getRole().name(), title, message)).collect(Collectors.toList());
                this.notificationRepository.saveAll(notifs);
            }
            return ResponseEntity.ok(new ApiResponse("success", "Custom notification sent successfully", null));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }
}


