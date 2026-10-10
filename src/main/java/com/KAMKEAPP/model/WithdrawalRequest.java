/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.persistence.Entity
 *  javax.persistence.GeneratedValue
 *  javax.persistence.GenerationType
 *  javax.persistence.Id
 */
package com.KAMKEAPP.model;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class WithdrawalRequest {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Double amount;
    @Enumerated(EnumType.STRING)
    private WithdrawalStatus status;
    private LocalDateTime requestDate;
    private String payoutId;

    public WithdrawalRequest() {
        this.requestDate = LocalDateTime.now();
        this.status = WithdrawalStatus.PENDING;
    }

    public WithdrawalRequest(Long userId, Double amount) {
        this.userId = userId;
        this.amount = amount;
        this.status = WithdrawalStatus.PENDING;
        this.requestDate = LocalDateTime.now();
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

    public Double getAmount() {
        return this.amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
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
        return this.requestDate;
    }

    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }

    public String getPayoutId() {
        return payoutId;
    }

    public void setPayoutId(String payoutId) {
        this.payoutId = payoutId;
    }
}

