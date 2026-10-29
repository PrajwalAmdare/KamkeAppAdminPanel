package com.KAMKEAPP.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Index;
import javax.persistence.Table;

@Entity
@Table(
    name = "withdrawal_requests",
    indexes = {
        @Index(name = "idx_withdrawal_user_status", columnList = "user_id, status"),
        @Index(name = "idx_withdrawal_payout_id", columnList = "razorpay_payout_id")
    }
)
public class WithdrawalRequest {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private WithdrawalStatus status;

    @Column(name = "request_date")
    private LocalDateTime requestDate;
    
    @Column(name = "razorpay_payout_id", length = 100)
    private String razorpayPayoutId;
    
    @Column(name = "failure_reason", length = 255)
    private String failureReason;
    
    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;
    
    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    public WithdrawalRequest() {
        this.requestDate = LocalDateTime.now();
        this.requestedAt = this.requestDate;
        this.status = WithdrawalStatus.PENDING;
    }

    public WithdrawalRequest(Long userId, BigDecimal amount) {
        this.userId = userId;
        this.amount = amount != null ? amount.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        this.status = WithdrawalStatus.PENDING;
        this.requestDate = LocalDateTime.now();
        this.requestedAt = this.requestDate;
    }

    public WithdrawalRequest(Long userId, Double amount) {
        this(userId, amount != null ? BigDecimal.valueOf(amount) : BigDecimal.ZERO);
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return this.userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount != null ? BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP) : null;
    }

    public Double getAmountValue() {
        return this.amount != null ? this.amount.doubleValue() : null;
    }

    public WithdrawalStatus getStatus() {
        return this.status;
    }

    public void setStatus(WithdrawalStatus status) {
        this.status = status;
    }

    public void setStatus(String status) {
        this.status = WithdrawalStatus.valueOf(status.toUpperCase());
    }

    public LocalDateTime getRequestDate() {
        return this.requestDate != null ? this.requestDate : this.requestedAt;
    }

    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
        this.requestedAt = requestDate;
    }

    public String getPayoutId() {
        return this.razorpayPayoutId;
    }

    public void setPayoutId(String payoutId) {
        this.razorpayPayoutId = payoutId;
    }

    public String getRazorpayPayoutId() {
        return razorpayPayoutId;
    }

    public void setRazorpayPayoutId(String razorpayPayoutId) {
        this.razorpayPayoutId = razorpayPayoutId;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt != null ? requestedAt : requestDate;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
        this.requestDate = requestedAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }
}
