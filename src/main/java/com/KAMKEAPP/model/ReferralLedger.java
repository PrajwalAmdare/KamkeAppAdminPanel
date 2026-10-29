package com.KAMKEAPP.model;

import java.math.BigDecimal;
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
import javax.persistence.UniqueConstraint;

@Entity
@Table(
    name = "referral_ledger",
    indexes = {
        @Index(name = "idx_ledger_user_created", columnList = "user_id, created_at"),
        @Index(name = "idx_ledger_membership_payment", columnList = "membership_payment_id"),
        @Index(name = "idx_ledger_source_user", columnList = "source_user_id")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_ledger_payment_type", columnNames = {"membership_payment_id", "type"})
    }
)
public class ReferralLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "source_user_id", nullable = true)
    private Long sourceUserId;

    @Column(name = "membership_payment_id", nullable = true)
    private Long membershipPaymentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private ReferralLedgerType type;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "commission_percent", nullable = true, precision = 5, scale = 2)
    private BigDecimal commissionPercent;

    @Column(name = "balance_after", nullable = false, precision = 15, scale = 2)
    private BigDecimal balanceAfter;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public ReferralLedger() {
        this.createdAt = LocalDateTime.now();
    }

    public ReferralLedger(Long userId, Long sourceUserId, Long membershipPaymentId,
                          ReferralLedgerType type, BigDecimal amount,
                          BigDecimal commissionPercent, BigDecimal balanceAfter) {
        this.userId = userId;
        this.sourceUserId = sourceUserId;
        this.membershipPaymentId = membershipPaymentId;
        this.type = type;
        this.amount = amount;
        this.commissionPercent = commissionPercent;
        this.balanceAfter = balanceAfter;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getSourceUserId() {
        return sourceUserId;
    }

    public void setSourceUserId(Long sourceUserId) {
        this.sourceUserId = sourceUserId;
    }

    public Long getMembershipPaymentId() {
        return membershipPaymentId;
    }

    public void setMembershipPaymentId(Long membershipPaymentId) {
        this.membershipPaymentId = membershipPaymentId;
    }

    public ReferralLedgerType getType() {
        return type;
    }

    public void setType(ReferralLedgerType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getCommissionPercent() {
        return commissionPercent;
    }

    public void setCommissionPercent(BigDecimal commissionPercent) {
        this.commissionPercent = commissionPercent;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
