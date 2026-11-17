package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.PayoutBankAccount;
import com.KAMKEAPP.model.PayoutBankAccountStatus;
import java.time.LocalDateTime;

public class PayoutBankAccountResponseDTO {
    private Long id;
    private Long userId;
    private String accountHolderName;
    private String bankName;
    private String ifscCode;
    private String accountNumberLastFour;
    private PayoutBankAccountStatus status;
    private String rejectionReason;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
    private String reviewedBy;

    public static PayoutBankAccountResponseDTO from(PayoutBankAccount account) {
        PayoutBankAccountResponseDTO dto = new PayoutBankAccountResponseDTO();
        dto.id = account.getId();
        dto.userId = account.getUserId();
        dto.accountHolderName = account.getAccountHolderName();
        dto.bankName = account.getBankName();
        dto.ifscCode = account.getIfscCode();
        dto.accountNumberLastFour = account.getAccountNumberLastFour();
        dto.status = account.getStatus();
        dto.rejectionReason = account.getRejectionReason();
        dto.submittedAt = account.getSubmittedAt();
        dto.reviewedAt = account.getReviewedAt();
        dto.reviewedBy = account.getReviewedBy();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public String getBankName() {
        return bankName;
    }

    public String getIfscCode() {
        return ifscCode;
    }

    public String getAccountNumberLastFour() {
        return accountNumberLastFour;
    }

    public PayoutBankAccountStatus getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }
}
