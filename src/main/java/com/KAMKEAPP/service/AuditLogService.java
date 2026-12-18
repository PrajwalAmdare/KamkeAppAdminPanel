package com.KAMKEAPP.service;

import com.KAMKEAPP.DTOs.PageResponseDTO;
import com.KAMKEAPP.model.AuditLog;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.AuditLogRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.util.Optional;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public AuditLog logAction(Long adminUserId, String adminUsername, String action,
                              String resource, String resourceId, String details, String ipAddress) {
        try {
            AuditLog entry = new AuditLog(adminUserId, adminUsername, action, resource, resourceId, details, ipAddress);
            return auditLogRepository.save(entry);
        } catch (Exception e) {
            log.error("Failed to write audit log for action {}: {}", action, e.getMessage());
            return null;
        }
    }

    @Transactional
    public AuditLog logAction(Authentication auth, HttpServletRequest request,
                              String action, String resource, String resourceId, String details) {
        String username = "ANONYMOUS";
        Long userId = null;
        if (auth != null && auth.getName() != null) {
            username = auth.getName();
            Optional<User> uOpt = userRepository.findFirstByUsernameOrderByIdDesc(username);
            if (!uOpt.isPresent()) {
                uOpt = userRepository.findFirstByMobileNoOrderByIdDesc(username);
            }
            if (!uOpt.isPresent()) {
                uOpt = userRepository.findByUsername(username);
            }
            if (uOpt.isPresent()) {
                userId = uOpt.get().getId();
            }
        }

        String ipAddress = "UNKNOWN";
        if (request != null) {
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.trim().isEmpty()) {
                ipAddress = forwarded.split(",")[0].trim();
            } else {
                ipAddress = request.getRemoteAddr();
            }
        }

        return logAction(userId, username, action, resource, resourceId, details, ipAddress);
    }

    public PageResponseDTO<AuditLog> getAuditLogs(int page, int size, String action, String search) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size));
        Page<AuditLog> result;

        if (action != null && !action.trim().isEmpty() && !"ALL".equalsIgnoreCase(action.trim())) {
            result = auditLogRepository.findByActionIgnoreCaseOrderByCreatedAtDesc(action.trim(), pageable);
        } else if (search != null && !search.trim().isEmpty()) {
            result = auditLogRepository.findByAdminUsernameContainingIgnoreCaseOrderByCreatedAtDesc(search.trim(), pageable);
        } else {
            result = auditLogRepository.findAllByOrderByCreatedAtDesc(pageable);
        }

        return new PageResponseDTO<>(result.getContent(), result.getTotalElements(), result.getTotalPages(),
                result.getNumber(), result.getSize());
    }
}
